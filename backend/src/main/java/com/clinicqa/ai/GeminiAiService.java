package com.clinicqa.ai;

import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.dto.QuestionAnswerDTO;
import com.clinicqa.exception.AiServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * GeminiAiService - integrates directly with the Google Gemini REST API.
 * Only active when AI is enabled (app.ai.enabled=true).
 */
@Service
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
@Slf4j
public class GeminiAiService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:gemini-1.5-flash}")
    private String model;

    private static final String GEMINI_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={apiKey}";

    private static final String SYSTEM_INSTRUCTION =
        "You are a clinical record summarization assistant. Answer ONLY using the supplied evidence records.\n\n" +
        "STRICT RULES:\n" +
        "1. Do NOT invent medical facts, diagnoses, medications, lab results, or dates.\n" +
        "2. If evidence is insufficient, say exactly: The available records do not contain sufficient information to answer this question.\n" +
        "3. If records conflict, describe the conflict instead of choosing one side.\n" +
        "4. Keep answers factual, concise, and include relevant dates.\n" +
        "5. Do NOT offer treatment recommendations or clinical decisions.\n" +
        "6. This is for educational purposes with synthetic data only.\n\n" +
        "Return ONLY a valid JSON object with this structure:\n" +
        "{\n" +
        "  \"answer\": \"Your clear factual answer\",\n" +
        "  \"evidenceSummary\": \"Brief summary of evidence used\",\n" +
        "  \"limitations\": \"What was not found or is uncertain\",\n" +
        "  \"hasConflict\": false,\n" +
        "  \"insufficientEvidence\": false,\n" +
        "  \"evidenceIds\": [1, 2, 3]\n" +
        "}\n";

    public QuestionAnswerDTO askQuestion(String question, Long patientId, List<EvidenceDTO> evidence) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiServiceException("GEMINI_API_KEY is not configured");
        }

        if (evidence == null || evidence.isEmpty()) {
            return QuestionAnswerDTO.builder()
                .question(question)
                .answer("I could not find sufficient evidence in the available patient records to answer this question.")
                .insufficientEvidence(true)
                .hasConflict(false)
                .aiEnabled(true)
                .aiModel(model)
                .evidence(new ArrayList<>())
                .build();
        }

        String evidenceContext = buildEvidenceContext(evidence);
        String userContent = SYSTEM_INSTRUCTION + "\n\nPatient ID: " + patientId +
            "\n\nQUESTION: " + question + "\n\nAVAILABLE EVIDENCE:\n" + evidenceContext +
            "\n\nAnswer the question based ONLY on the evidence above. Return valid JSON.";

        try {
            String rawResponse = callGeminiApi(userContent);
            log.debug("Raw AI response for patient {}: {}", patientId, rawResponse);
            return parseAiResponse(rawResponse, question, evidence);
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Gemini API call failed for patient {}: {}", patientId, ex.getMessage());
            throw new AiServiceException("Failed to get AI response: " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    private String callGeminiApi(String prompt) {
        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> content = new HashMap<>();
        content.put("role", "user");
        List<Map<String, Object>> parts = new ArrayList<>();
        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);
        parts.add(part);
        content.put("parts", parts);
        contents.add(content);
        requestBody.put("contents", contents);

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.1);
        generationConfig.put("maxOutputTokens", 4096);
        requestBody.put("generationConfig", generationConfig);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
            GEMINI_URL, entity, String.class, model, apiKey);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new AiServiceException("Gemini API returned status: " + response.getStatusCode());
        }

        try {
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText();
        } catch (Exception ex) {
            throw new AiServiceException("Failed to parse Gemini response: " + ex.getMessage(), ex);
        }
    }

    private String buildEvidenceContext(List<EvidenceDTO> evidence) {
        StringBuilder sb = new StringBuilder();
        for (EvidenceDTO e : evidence) {
            sb.append("[Evidence #").append(e.getId())
              .append(" | Type: ").append(e.getRecordType());
            if (e.getRecordDate() != null) sb.append(" | Date: ").append(e.getRecordDate());
            sb.append("]\n").append(e.getChunkText()).append("\n\n");
        }
        return sb.toString();
    }

    private QuestionAnswerDTO parseAiResponse(String rawResponse, String question, List<EvidenceDTO> evidence) {
        try {
            String jsonStr = rawResponse.trim();
            if (jsonStr.startsWith("```json")) jsonStr = jsonStr.substring(7);
            if (jsonStr.startsWith("```")) jsonStr = jsonStr.substring(3);
            if (jsonStr.endsWith("```")) jsonStr = jsonStr.substring(0, jsonStr.length() - 3);
            jsonStr = jsonStr.trim();

            JsonNode node = objectMapper.readTree(jsonStr);

            String answer = node.has("answer") ? node.get("answer").asText() : rawResponse;
            String evidenceSummary = node.has("evidenceSummary") ? node.get("evidenceSummary").asText() : null;
            String limitations = node.has("limitations") ? node.get("limitations").asText() : null;
            boolean hasConflict = node.has("hasConflict") && node.get("hasConflict").asBoolean();
            boolean insufficientEvidence = node.has("insufficientEvidence") && node.get("insufficientEvidence").asBoolean();

            List<Long> evidenceIds = null;
            if (node.has("evidenceIds") && node.get("evidenceIds").isArray()) {
                evidenceIds = new ArrayList<>();
                for (JsonNode idNode : node.get("evidenceIds")) {
                    evidenceIds.add(idNode.asLong());
                }
            }

            List<EvidenceDTO> citedEvidence = evidence;
            if (evidenceIds != null && !evidenceIds.isEmpty()) {
                final List<Long> finalIds = evidenceIds;
                citedEvidence = evidence.stream()
                    .filter(e -> finalIds.contains(e.getId()))
                    .collect(Collectors.toList());
            }

            return QuestionAnswerDTO.builder()
                .question(question)
                .answer(answer)
                .evidence(citedEvidence)
                .evidenceIds(evidenceIds)
                .evidenceSummary(evidenceSummary)
                .limitations(limitations)
                .hasConflict(hasConflict)
                .insufficientEvidence(insufficientEvidence)
                .aiEnabled(true)
                .aiModel(model)
                .build();

        } catch (Exception ex) {
            log.warn("Could not parse AI JSON response: {}", ex.getMessage());
            return QuestionAnswerDTO.builder()
                .question(question)
                .answer(rawResponse)
                .evidence(evidence)
                .aiEnabled(true)
                .aiModel(model)
                .limitations("Response parsing warning: " + ex.getMessage())
                .build();
        }
    }
}
