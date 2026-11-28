package com.clinicqa.controller;

import com.clinicqa.dto.ApiResponse;
import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.evidence.EvidenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evidence")
@RequiredArgsConstructor
@Tag(name = "Evidence", description = "Evidence chunk retrieval for citation verification")
public class EvidenceController {

    private final EvidenceService evidenceService;

    @GetMapping("/{evidenceId}")
    @Operation(summary = "Get a specific evidence chunk by ID")
    public ResponseEntity<ApiResponse<EvidenceDTO>> getEvidence(@PathVariable Long evidenceId) {
        EvidenceDTO evidence = evidenceService.getEvidenceById(evidenceId);
        return ResponseEntity.ok(ApiResponse.success(evidence));
    }
}
