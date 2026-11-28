package com.clinicqa.controller;

import com.clinicqa.dto.ApiResponse;
import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.dto.ImportJobDTO;
import com.clinicqa.evidence.EvidenceService;
import com.clinicqa.importdata.SyntheaImportService;
import com.clinicqa.entity.ImportJob;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Data Import", description = "Synthea CSV dataset import endpoints")
public class ImportController {

    private final SyntheaImportService importService;

    @Value("${app.csv.directory:./dataset/csv}")
    private String defaultCsvDirectory;

    @PostMapping("/synthea")
    @Operation(summary = "Start Synthea CSV import from configured directory")
    public ResponseEntity<ApiResponse<ImportJobDTO>> importSynthea(
            @RequestBody(required = false) Map<String, String> body) {
        String csvDir = (body != null && body.containsKey("csvDirectory"))
            ? body.get("csvDirectory")
            : defaultCsvDirectory;

        log.info("Starting Synthea import from directory: {}", csvDir);

        // Validate directory
        java.io.File dir = new java.io.File(csvDir);
        if (!dir.exists()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Directory not found: " + csvDir +
                    ". Please place your Synthea CSV files in the dataset/csv folder."));
        }

        ImportJob job = importService.createJob("Synthea Import from: " + csvDir);
        importService.importFromDirectory(csvDir, job.getId());

        ImportJobDTO jobDTO = ImportJobDTO.builder()
            .id(job.getId())
            .jobName(job.getJobName())
            .status(ImportJob.ImportStatus.RUNNING.name())
            .build();

        return ResponseEntity.ok(ApiResponse.success(jobDTO,
            "Import started. Poll /api/import/status for progress."));
    }

    @GetMapping("/status")
    @Operation(summary = "Get all import jobs and their status")
    public ResponseEntity<ApiResponse<List<ImportJobDTO>>> getImportStatus() {
        return ResponseEntity.ok(ApiResponse.success(importService.getAllJobs()));
    }

    @GetMapping("/status/{jobId}")
    @Operation(summary = "Get status of a specific import job")
    public ResponseEntity<ApiResponse<ImportJobDTO>> getJobStatus(@PathVariable Long jobId) {
        return importService.getJobById(jobId)
            .map(job -> ResponseEntity.ok(ApiResponse.success(job)))
            .orElse(ResponseEntity.notFound().build());
    }
}
