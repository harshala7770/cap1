package com.clinicqa.rag;

import com.clinicqa.ai.GeminiAiService;
import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.dto.QuestionAnswerDTO;
import com.clinicqa.entity.EvidenceChunk;
import com.clinicqa.entity.Patient;
import com.clinicqa.entity.QuestionHistory;
import com.clinicqa.evidence.EvidenceService;
import com.clinicqa.repository.AllergyRepository;
import com.clinicqa.repository.EvidenceChunkRepository;
import com.clinicqa.repository.ObservationRepository;
import com.clinicqa.repository.ConditionRepository;
import com.clinicqa.repository.MedicationRepository;
import com.clinicqa.repository.ProcedureRepository;
import com.clinicqa.repository.QuestionHistoryRepository;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG Pipeline Service - Retrieval Augmented Generation for clinical QA.
 *
 * Pipeline:
 * 1. Validate patient exists
 * 2. Extract specific medical entity terms from question
 * 3. Score every evidence chunk against those terms
 * 4. Return only chunks above a relevance threshold
 * 5. Build structured answer or delegate to AI
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final PatientService patientService;
    private final EvidenceService evidenceService;
    private final EvidenceChunkRepository evidenceChunkRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final AllergyRepository allergyRepository;
    private final ProcedureRepository procedureRepository;
    private final QuestionHistoryRepository questionHistoryRepository;

    @Autowired(required = false)
    private GeminiAiService geminiAiService;

    @Value("${app.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${app.ai.evidence-sufficiency-threshold:0.3}")
    private double evidenceSufficiencyThreshold;

    // ─── Stop words: question scaffolding and clinical meta-words that should not drive retrieval ───
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "what","is","are","does","do","has","have","had","was","were","been","be",
        "the","a","an","this","that","these","those","their","its",
        "patient","patients","current","recent","latest","any","all","about","show","tell","me",
        "did","which","who","when","where","how","find","list","give","provide",
        "information","regarding","please","can","could","would","should",
        "summarize","summarise","summary","describe","explain","review",
        // clinical meta-words (category hints, NOT entity terms)
        "diagnosis","diagnose","diagnosed","condition","conditions","medical",
        "medication","medications","drug","drugs","prescription","prescriptions",
        "lab","test","tests","result","results","observation","observations",
        "procedure","procedures","treatment","treatments",
        "visit","history","status","report","reports","record","records",
        "symptom","symptoms","problem","problems","issue","issues",
        "clinical","health","healthcare","care","note","notes",
        // conjunctions & prepositions
        "and","or","for","with","of","to","in","on","at","from","by",
        "not","no","yes","only","just","also","even","very","most","more",
        "having","been","being","about","into","onto","over","under","up",
        "get","got","take","taken","use","used","using","know","known"
    ));

    // ─── Synonym / normalization map ───
    private static final Map<String, String> SYNONYMS = new HashMap<>();
    static {
        SYNONYMS.put("htn", "hypertension");
        SYNONYMS.put("dm", "diabetes");
        SYNONYMS.put("dm2", "diabetes");
        SYNONYMS.put("t2dm", "diabetes");
        SYNONYMS.put("allergic", "allergy");
        SYNONYMS.put("allergies", "allergy");
        SYNONYMS.put("allergic reaction", "allergy");
        SYNONYMS.put("high blood pressure", "hypertension");
        SYNONYMS.put("high bp", "hypertension");
        SYNONYMS.put("sugar", "diabetes");
        SYNONYMS.put("copd", "chronic obstructive pulmonary");
        SYNONYMS.put("cad", "coronary artery disease");
        SYNONYMS.put("chf", "heart failure");
        SYNONYMS.put("mi", "myocardial infarction");
        SYNONYMS.put("cvd", "cardiovascular disease");
        SYNONYMS.put("ckd", "chronic kidney disease");
        SYNONYMS.put("covid", "covid");
        SYNONYMS.put("coronavirus", "covid");
        SYNONYMS.put("sars", "covid");
        SYNONYMS.put("bp", "blood pressure");
        SYNONYMS.put("hba1c", "hemoglobin a1c");
        SYNONYMS.put("a1c", "hemoglobin a1c");
        SYNONYMS.put("ldl", "low-density lipoprotein");
        SYNONYMS.put("hdl", "high-density lipoprotein");
        SYNONYMS.put("bmi", "body mass index");
        SYNONYMS.put("ekg", "electrocardiogram");
        SYNONYMS.put("ecg", "electrocardiogram");
        SYNONYMS.put("urti", "upper respiratory infection");
        SYNONYMS.put("uti", "urinary tract infection");
        SYNONYMS.put("anxiety", "anxiety");
        SYNONYMS.put("depression", "depression");
        SYNONYMS.put("asthma", "asthma");
        SYNONYMS.put("allerg", "allergy");
        SYNONYMS.put("allergic", "allergy");
    }

    @Transactional
    public QuestionAnswerDTO answerQuestion(Long patientId, String question, int maxEvidence) {
        log.info("RAG pipeline: patient={}, question='{}'", patientId, question);

        // Step 1: Validate patient
        Patient patient = patientService.findPatientOrThrow(patientId);

        // Step 2: Retrieve relevant evidence from structured DB
        List<EvidenceDTO> evidence = retrieveRelevantEvidence(patientId, question, maxEvidence);

        log.info("Retrieved {} evidence chunks for question", evidence.size());

        // Step 3: Assess evidence sufficiency
        boolean insufficientEvidence = evidence.isEmpty();

        QuestionAnswerDTO answer;

        if (!aiEnabled || geminiAiService == null) {
            // AI not configured - return structured evidence without AI
            answer = buildStructuredAnswer(question, evidence, insufficientEvidence);
        } else {
            // AI enabled - pass to Gemini
            try {
                answer = geminiAiService.askQuestion(question, patientId, evidence);
                // Verify cited evidence belongs to this patient
                if (answer.getEvidenceIds() != null) {
                    List<Long> verified = answer.getEvidenceIds().stream()
                        .filter(id -> evidenceService.verifyEvidenceBelongsToPatient(id, patientId))
                        .collect(Collectors.toList());
                    answer.setEvidenceIds(verified);
                }
            } catch (Exception ex) {
                log.error("AI call failed, returning structured fallback: {}", ex.getMessage());
                answer = buildStructuredAnswer(question, evidence, insufficientEvidence);
                answer.setLimitations("AI service unavailable. Showing retrieved evidence. Error: " + ex.getMessage());
            }
        }

        // Step 4: Save question history
        saveQuestionHistory(patient, question, answer);

        return answer;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  CORE: Entity-based, scored retrieval
    // ─────────────────────────────────────────────────────────────────────────

    private List<EvidenceDTO> retrieveRelevantEvidence(Long patientId, String question, int maxEvidence) {
        String lowerQ = question.toLowerCase().trim();

        // Phase 1: Extract entity terms (remove stop-words, normalise synonyms)
        List<String> entityTerms = extractEntityTerms(lowerQ);
        log.debug("Extracted entity terms: {} from question: '{}'", entityTerms, lowerQ);

        // Phase 2: Load all evidence chunks for this patient
        List<EvidenceChunk> allChunks = evidenceChunkRepository.findByPatientId(patientId);
        if (allChunks.isEmpty()) {
            log.debug("No evidence chunks found for patient {}", patientId);
            return new ArrayList<>();
        }

        // Phase 3: If no specific terms extracted (e.g. "summarize medical history"),
        // return all chunks up to maxEvidence as a broad overview
        if (entityTerms.isEmpty()) {
            log.debug("No entity terms found — returning full history overview (up to {})", maxEvidence);
            return allChunks.stream()
                .limit(maxEvidence)
                .map(evidenceService::toDTO)
                .collect(Collectors.toList());
        }

        // Phase 4: Score every chunk
        List<ScoredEvidence> scored = allChunks.stream()
            .map(chunk -> new ScoredEvidence(chunk, scoreChunk(chunk.getChunkText(), lowerQ, entityTerms)))
            .filter(s -> s.score > 0)
            .sorted((a, b) -> Double.compare(b.score, a.score))
            .collect(Collectors.toList());

        if (scored.isEmpty()) {
            log.debug("No chunks scored > 0 for entity terms: {}", entityTerms);
            return new ArrayList<>();
        }

        // Phase 5: Dynamic threshold — only keep chunks within 40% of best score
        double maxScore = scored.get(0).score;
        double threshold = Math.max(1.5, maxScore * 0.40);

        List<EvidenceDTO> result = scored.stream()
            .filter(s -> s.score >= threshold)
            .limit(maxEvidence)
            .map(s -> evidenceService.toDTO(s.chunk))
            .collect(Collectors.toList());

        log.debug("Scored {} chunks, threshold={}, returning {} chunks", scored.size(), threshold, result.size());
        return result;
    }

    /**
     * Extract meaningful medical entity terms by removing stop-words and normalising synonyms.
     */
    private List<String> extractEntityTerms(String lowerQ) {
        // Apply phrase-level synonym expansion first
        String normalised = lowerQ;
        for (Map.Entry<String, String> entry : SYNONYMS.entrySet()) {
            if (normalised.contains(entry.getKey())) {
                normalised = normalised.replace(entry.getKey(), entry.getValue());
            }
        }

        // Split on whitespace and punctuation
        String[] tokens = normalised.split("[\\s,;.?!()\\-/]+");

        List<String> terms = Arrays.stream(tokens)
            .map(String::trim)
            .map(w -> w.replaceAll("[^a-z0-9]", ""))
            .filter(w -> w.length() >= 3)
            .filter(w -> !STOP_WORDS.contains(w))
            .distinct()
            .collect(Collectors.toList());

        // Also add stemmed variations for common medical suffixes
        List<String> expanded = new ArrayList<>(terms);
        for (String term : terms) {
            // e.g. "hypertensive" → "hypertension" handled by stem check in scoring
            if (term.endsWith("tion") && term.length() > 6) {
                // "hypertension" → keep as is
            }
            if (term.endsWith("ic") && term.length() > 4) {
                expanded.add(term.substring(0, term.length() - 2)); // "diabetic" → "diabet"
            }
            if (term.endsWith("ive") && term.length() > 4) {
                expanded.add(term.substring(0, term.length() - 3)); // "hypertensive" → "hypertens"
            }
            if (term.endsWith("ity") && term.length() > 4) {
                expanded.add(term.substring(0, term.length() - 3)); // "obesity" → "obes"
            }
        }

        return expanded.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Score a single evidence chunk against the question and extracted entity terms.
     * Higher score = more relevant.
     */
    private double scoreChunk(String rawChunkText, String lowerQ, List<String> terms) {
        if (rawChunkText == null || rawChunkText.isBlank()) return 0;
        String chunkLower = rawChunkText.toLowerCase();

        double score = 0;

        // Exact full-question phrase match (very strong signal)
        if (chunkLower.contains(lowerQ)) score += 20;

        // Term-level scoring: longer terms = more specific = higher weight
        for (String term : terms) {
            if (term.length() < 3) continue;
            if (chunkLower.contains(term)) {
                // Base score + length bonus (longer term = more specific)
                score += 2.0 + (term.length() * 0.5);
            } else {
                // Partial prefix match for stemming (e.g. "diabet" matches "diabetic", "diabetes")
                if (term.length() >= 5) {
                    String prefix = term.substring(0, Math.min(term.length(), 6));
                    if (chunkLower.contains(prefix)) {
                        score += 1.0 + (term.length() * 0.2);
                    }
                }
            }
        }

        return score;
    }

    // ─── Inner helper class ───
    private static class ScoredEvidence {
        final EvidenceChunk chunk;
        final double score;

        ScoredEvidence(EvidenceChunk chunk, double score) {
            this.chunk = chunk;
            this.score = score;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Structured answer builder
    // ─────────────────────────────────────────────────────────────────────────

    private QuestionAnswerDTO buildStructuredAnswer(String question, List<EvidenceDTO> evidence, boolean insufficient) {

        if (insufficient || evidence.isEmpty()) {
            // Extract terms for a friendly "not found" message
            List<String> terms = extractEntityTerms(question.toLowerCase());
            String notFoundMsg = terms.isEmpty()
                ? "Could not understand the question — please rephrase using specific medical terms (e.g. 'hypertension', 'metformin', 'blood pressure')."
                : "No records found in this patient's history matching: " + String.join(", ", terms) + ". "
                  + "If this condition exists, ensure evidence has been built via Patient Details → Build Evidence.";

            return QuestionAnswerDTO.builder()
                .question(question)
                .answer(notFoundMsg)
                .insufficientEvidence(true)
                .hasConflict(false)
                .aiEnabled(false)
                .limitations("No matching evidence found. To enable AI-powered answers, set GEMINI_API_KEY and app.ai.enabled=true.")
                .evidence(new ArrayList<>())
                .build();
        }

        // Extract the entity terms we found
        List<String> terms = extractEntityTerms(question.toLowerCase());
        String termSummary = terms.isEmpty() ? "your query" : String.join(", ", terms);

        // Group by record type for a readable summary
        Map<String, List<EvidenceDTO>> grouped = evidence.stream()
            .collect(Collectors.groupingBy(e -> e.getRecordType() != null ? e.getRecordType() : "RECORD"));

        StringBuilder answerBuilder = new StringBuilder();
        answerBuilder.append("Based on ")
            .append(evidence.size())
            .append(" record(s) matching \"")
            .append(termSummary)
            .append("\" in this patient's history:\n\n");

        grouped.forEach((type, items) -> {
            answerBuilder.append("▪ ").append(type).append(" (").append(items.size()).append("):\n");
            items.forEach(e -> {
                String text = e.getChunkText();
                if (text != null && !text.isBlank()) {
                    String trimmed = text.length() > 300 ? text.substring(0, 300) + "…" : text;
                    answerBuilder.append("  • ").append(trimmed).append("\n");
                }
            });
            answerBuilder.append("\n");
        });

        answerBuilder.append("ℹ️ Enable the AI engine (GEMINI_API_KEY + app.ai.enabled=true) for a synthesized clinical interpretation.");

        String evidenceSummary = evidence.stream()
            .map(e -> "- [" + e.getRecordType() + "] " + e.getChunkText())
            .collect(Collectors.joining("\n"));

        List<Long> evidenceIds = evidence.stream().map(EvidenceDTO::getId).collect(Collectors.toList());

        return QuestionAnswerDTO.builder()
            .question(question)
            .answer(answerBuilder.toString())
            .evidence(evidence)
            .evidenceIds(evidenceIds)
            .evidenceSummary(evidenceSummary)
            .insufficientEvidence(false)
            .hasConflict(false)
            .aiEnabled(false)
            .limitations("AI engine not configured. Set GEMINI_API_KEY and app.ai.enabled=true for AI-synthesized answers.")
            .build();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void saveQuestionHistory(Patient patient, String question, QuestionAnswerDTO answer) {
        try {
            String evidenceIds = answer.getEvidenceIds() != null
                ? answer.getEvidenceIds().stream().map(String::valueOf).collect(Collectors.joining(","))
                : null;

            QuestionHistory history = QuestionHistory.builder()
                .patient(patient)
                .question(question)
                .answer(answer.getAnswer())
                .evidenceIds(evidenceIds)
                .hasConflict(answer.getHasConflict() != null && answer.getHasConflict())
                .insufficientEvidence(answer.getInsufficientEvidence() != null && answer.getInsufficientEvidence())
                .limitations(answer.getLimitations())
                .build();
            questionHistoryRepository.save(history);
        } catch (Exception ex) {
            log.warn("Failed to save question history: {}", ex.getMessage());
        }
    }
}
