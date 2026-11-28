package com.clinicqa.evaluation;

import com.clinicqa.dto.EvaluationResultDTO;
import com.clinicqa.dto.EvaluationRunDTO;
import com.clinicqa.dto.QuestionAnswerDTO;
import com.clinicqa.entity.EvaluationResult;
import com.clinicqa.entity.Patient;
import com.clinicqa.exception.ResourceNotFoundException;
import com.clinicqa.rag.RagService;
import com.clinicqa.repository.EvaluationResultRepository;
import com.clinicqa.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvaluationService {

    private final EvaluationResultRepository evaluationResultRepository;
    private final PatientRepository patientRepository;
    private final RagService ragService;

    // Built-in test questions per record type
    private static final List<Map<String, String>> TEST_QUESTIONS = List.of(
        Map.of("question", "What conditions has this patient been diagnosed with?", "category", "conditions"),
        Map.of("question", "What medications is the patient currently taking?", "category", "medications"),
        Map.of("question", "Does the patient have any known allergies?", "category", "allergies"),
        Map.of("question", "What procedures has the patient undergone?", "category", "procedures"),
        Map.of("question", "What are the most recent laboratory results?", "category", "observations"),
        Map.of("question", "When was the patient's last medical encounter?", "category", "encounters")
    );

    @Transactional
    public EvaluationRunDTO runEvaluation(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));

        String runId = UUID.randomUUID().toString().substring(0, 8);
        log.info("Starting evaluation run {} for patient {}", runId, patientId);

        List<EvaluationResult> results = new ArrayList<>();

        for (Map<String, String> testCase : TEST_QUESTIONS) {
            String question = testCase.get("question");
            String category = testCase.get("category");
            try {
                QuestionAnswerDTO answer = ragService.answerQuestion(patientId, question, 10);

                double relevanceScore = computeRelevanceScore(answer);
                double citationScore = computeCitationScore(answer);
                double factualScore = computeFactualScore(answer);

                EvaluationResult result = EvaluationResult.builder()
                    .patientId(patientId)
                    .question(question)
                    .generatedAnswer(answer.getAnswer())
                    .evidenceCount(answer.getEvidence() != null ? answer.getEvidence().size() : 0)
                    .hasConflict(answer.getHasConflict())
                    .insufficientEvidence(answer.getInsufficientEvidence())
                    .relevanceScore(relevanceScore)
                    .factualAccuracyScore(factualScore)
                    .citationScore(citationScore)
                    .evaluationNotes("Category: " + category +
                        (answer.getInsufficientEvidence() ? " | Insufficient evidence" : "") +
                        (answer.getHasConflict() ? " | Conflict detected" : ""))
                    .runId(runId)
                    .build();

                results.add(evaluationResultRepository.save(result));
                log.debug("Evaluated question '{}': relevance={}, citation={}", question, relevanceScore, citationScore);

            } catch (Exception e) {
                log.error("Evaluation failed for question '{}': {}", question, e.getMessage());
                EvaluationResult failResult = EvaluationResult.builder()
                    .patientId(patientId)
                    .question(question)
                    .generatedAnswer("EVALUATION_ERROR: " + e.getMessage())
                    .evidenceCount(0)
                    .hasConflict(false)
                    .insufficientEvidence(true)
                    .relevanceScore(0.0)
                    .factualAccuracyScore(0.0)
                    .citationScore(0.0)
                    .evaluationNotes("Error: " + e.getMessage())
                    .runId(runId)
                    .build();
                results.add(evaluationResultRepository.save(failResult));
            }
        }

        return buildRunSummary(runId, patientId, results);
    }

    public EvaluationRunDTO getLatestResults(Long patientId) {
        List<EvaluationResult> results = evaluationResultRepository
            .findByPatientIdOrderByCreatedAtDesc(patientId);
        return buildRunSummary("latest", patientId, results);
    }

    public List<EvaluationRunDTO> getAllResults() {
        List<EvaluationResult> all = evaluationResultRepository.findTop50ByOrderByCreatedAtDesc();
        // group by runId
        Map<String, List<EvaluationResult>> grouped = all.stream()
            .collect(Collectors.groupingBy(r -> r.getRunId() != null ? r.getRunId() : "unknown"));

        return grouped.entrySet().stream()
            .map(e -> buildRunSummary(e.getKey(), null, e.getValue()))
            .sorted(Comparator.comparing(r -> r.getRunId()))
            .collect(Collectors.toList());
    }

    // ---- Score computation helpers ----

    private double computeRelevanceScore(QuestionAnswerDTO answer) {
        if (answer.getInsufficientEvidence() == Boolean.TRUE) return 0.3;
        int evidenceCount = answer.getEvidence() != null ? answer.getEvidence().size() : 0;
        if (evidenceCount == 0) return 0.0;
        if (evidenceCount >= 5) return 1.0;
        return 0.5 + (evidenceCount / 10.0);
    }

    private double computeCitationScore(QuestionAnswerDTO answer) {
        if (answer.getEvidence() == null || answer.getEvidence().isEmpty()) return 0.0;
        // Check if answer text references evidence numerically
        String answerText = answer.getAnswer() != null ? answer.getAnswer().toLowerCase() : "";
        boolean hasNumberedCitations = answerText.contains("[1]") || answerText.contains("(1)") || answerText.contains("#1");
        return hasNumberedCitations ? 1.0 : 0.6;
    }

    private double computeFactualScore(QuestionAnswerDTO answer) {
        if (answer.getAnswer() == null || answer.getAnswer().isBlank()) return 0.0;
        // Heuristic: answers that acknowledge uncertainty are factually conservative (good)
        String lower = answer.getAnswer().toLowerCase();
        boolean acknowledgesUncertainty = lower.contains("not documented") || lower.contains("no record")
            || lower.contains("insufficient") || lower.contains("based on the available");
        if (answer.getInsufficientEvidence() == Boolean.TRUE && acknowledgesUncertainty) return 0.9;
        if (answer.getEvidence() != null && !answer.getEvidence().isEmpty()) return 0.85;
        return 0.5;
    }

    private EvaluationRunDTO buildRunSummary(String runId, Long patientId, List<EvaluationResult> results) {
        OptionalDouble avgRelevance = results.stream()
            .filter(r -> r.getRelevanceScore() != null)
            .mapToDouble(EvaluationResult::getRelevanceScore)
            .average();
        OptionalDouble avgFactual = results.stream()
            .filter(r -> r.getFactualAccuracyScore() != null)
            .mapToDouble(EvaluationResult::getFactualAccuracyScore)
            .average();
        OptionalDouble avgCitation = results.stream()
            .filter(r -> r.getCitationScore() != null)
            .mapToDouble(EvaluationResult::getCitationScore)
            .average();

        long failures = results.stream()
            .filter(r -> r.getGeneratedAnswer() != null && r.getGeneratedAnswer().startsWith("EVALUATION_ERROR"))
            .count();

        return EvaluationRunDTO.builder()
            .runId(runId)
            .patientId(patientId)
            .totalQuestions(results.size())
            .successCount((int)(results.size() - failures))
            .failureCount((int)failures)
            .avgRelevanceScore(avgRelevance.isPresent() ? Math.round(avgRelevance.getAsDouble() * 100.0) / 100.0 : null)
            .avgFactualAccuracyScore(avgFactual.isPresent() ? Math.round(avgFactual.getAsDouble() * 100.0) / 100.0 : null)
            .avgCitationScore(avgCitation.isPresent() ? Math.round(avgCitation.getAsDouble() * 100.0) / 100.0 : null)
            .summary(String.format("Run %s: %d/%d questions answered, avg relevance=%.2f",
                runId, results.size() - failures, results.size(), avgRelevance.orElse(0.0)))
            .results(results.stream().map(this::toDTO).collect(Collectors.toList()))
            .build();
    }

    private EvaluationResultDTO toDTO(EvaluationResult r) {
        return EvaluationResultDTO.builder()
            .id(r.getId())
            .patientId(r.getPatientId())
            .question(r.getQuestion())
            .generatedAnswer(r.getGeneratedAnswer())
            .evidenceCount(r.getEvidenceCount())
            .hasConflict(r.getHasConflict())
            .insufficientEvidence(r.getInsufficientEvidence())
            .relevanceScore(r.getRelevanceScore())
            .factualAccuracyScore(r.getFactualAccuracyScore())
            .citationScore(r.getCitationScore())
            .evaluationNotes(r.getEvaluationNotes())
            .runId(r.getRunId())
            .createdAt(r.getCreatedAt())
            .build();
    }
}
