package com.clinicqa.controller;

import com.clinicqa.dto.ApiResponse;
import com.clinicqa.dto.EvaluationRunDTO;
import com.clinicqa.evaluation.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluation")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Evaluation", description = "RAG pipeline evaluation endpoints")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/run/{patientId}")
    @Operation(summary = "Run evaluation for a patient using built-in test questions")
    public ResponseEntity<ApiResponse<EvaluationRunDTO>> runEvaluation(@PathVariable Long patientId) {
        log.info("Running evaluation for patient {}", patientId);
        EvaluationRunDTO result = evaluationService.runEvaluation(patientId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/results/{patientId}")
    @Operation(summary = "Get latest evaluation results for a patient")
    public ResponseEntity<ApiResponse<EvaluationRunDTO>> getResults(@PathVariable Long patientId) {
        EvaluationRunDTO result = evaluationService.getLatestResults(patientId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/results")
    @Operation(summary = "Get all evaluation results (last 50)")
    public ResponseEntity<ApiResponse<List<EvaluationRunDTO>>> getAllResults() {
        List<EvaluationRunDTO> results = evaluationService.getAllResults();
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
