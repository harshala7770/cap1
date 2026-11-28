package com.clinicqa.controller;

import com.clinicqa.dto.ApiResponse;
import com.clinicqa.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "System health and status endpoints")
public class HealthController {

    private final PatientRepository patientRepository;
    private final ObservationRepository observationRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final MedicalDocumentRepository documentRepository;
    private final ImportJobRepository importJobRepository;

    @Value("${app.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:gemini-1.5-flash}")
    private String aiModel;

    @GetMapping("/status")
    @Operation(summary = "Get system status and statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();

        // Database stats
        Map<String, Object> db = new LinkedHashMap<>();
        long patientCount = 0;
        boolean dbOk = false;
        try {
            patientCount = patientRepository.count();
            dbOk = true;
        } catch (Exception e) {
            db.put("error", e.getMessage());
        }
        db.put("connected", dbOk);
        db.put("patients", patientCount);
        db.put("observations", dbOk ? observationRepository.count() : 0);
        db.put("conditions", dbOk ? conditionRepository.count() : 0);
        db.put("medications", dbOk ? medicationRepository.count() : 0);
        db.put("documents", dbOk ? documentRepository.count() : 0);
        status.put("database", db);

        // AI status
        Map<String, Object> ai = new LinkedHashMap<>();
        ai.put("enabled", aiEnabled);
        ai.put("configured", aiEnabled && apiKey != null && !apiKey.isBlank());
        ai.put("model", aiModel);
        ai.put("mode", (aiEnabled && apiKey != null && !apiKey.isBlank()) ? "AI_POWERED" : "EVIDENCE_RETRIEVAL");
        status.put("ai", ai);

        // Dataset status
        Map<String, Object> dataset = new LinkedHashMap<>();
        boolean hasDemoData = dbOk && patientCount > 0 && patientRepository.findAll().stream()
            .anyMatch(p -> p.getSyntheaId() != null && p.getSyntheaId().startsWith("DEMO-"));
        boolean hasRealData = dbOk && patientCount > 0 && patientRepository.findAll().stream()
            .anyMatch(p -> p.getSyntheaId() != null && !p.getSyntheaId().startsWith("DEMO-"));
        dataset.put("loaded", dbOk && patientCount > 0);
        dataset.put("patientCount", patientCount);
        dataset.put("hasDemoData", hasDemoData);
        dataset.put("hasRealData", hasRealData);
        dataset.put("dataMode", hasRealData ? "SYNTHEA" : (hasDemoData ? "DEMO" : "EMPTY"));
        status.put("dataset", dataset);

        // Import jobs
        Map<String, Object> importStatus = new LinkedHashMap<>();
        try {
            long totalJobs = importJobRepository.count();
            importStatus.put("totalJobs", totalJobs);
        } catch (Exception e) {
            importStatus.put("totalJobs", 0);
        }
        status.put("import", importStatus);

        // Vector retrieval (keyword-based)
        Map<String, Object> retrieval = new LinkedHashMap<>();
        retrieval.put("type", "KEYWORD_MYSQL");
        retrieval.put("vectorDb", "N/A (using MySQL evidence_chunks)");
        retrieval.put("operational", dbOk);
        status.put("retrieval", retrieval);

        status.put("timestamp", LocalDateTime.now().toString());
        status.put("version", "1.0.0");

        return ResponseEntity.ok(ApiResponse.success(status));
    }

    @GetMapping("/ping")
    @Operation(summary = "Simple ping check")
    public ResponseEntity<ApiResponse<String>> ping() {
        return ResponseEntity.ok(ApiResponse.success("pong"));
    }
}
