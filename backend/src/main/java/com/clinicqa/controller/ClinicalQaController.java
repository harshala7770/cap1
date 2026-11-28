package com.clinicqa.controller;

import com.clinicqa.dto.*;
import com.clinicqa.rag.RagService;
import com.clinicqa.timeline.TimelineService;
import com.clinicqa.analytics.LabTrendService;
import com.clinicqa.evidence.ContradictionService;
import com.clinicqa.evidence.EvidenceService;
import com.clinicqa.document.DocumentService;
import com.clinicqa.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Clinical QA", description = "AI question answering, timeline, lab trends, contradictions, documents")
public class ClinicalQaController {

    private final RagService ragService;
    private final TimelineService timelineService;
    private final LabTrendService labTrendService;
    private final ContradictionService contradictionService;
    private final EvidenceService evidenceService;
    private final DocumentService documentService;
    private final PatientService patientService;

    @PostMapping("/{id}/ask")
    @Operation(summary = "Ask a clinical question about a patient (RAG-powered)")
    public ResponseEntity<ApiResponse<QuestionAnswerDTO>> askQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequestDTO request) {
        int maxEvidence = request.getMaxEvidence() != null ? request.getMaxEvidence() : 10;
        QuestionAnswerDTO answer = ragService.answerQuestion(id, request.getQuestion(), maxEvidence);
        return ResponseEntity.ok(ApiResponse.success(answer));
    }

    @GetMapping("/{id}/timeline")
    @Operation(summary = "Get patient medical history timeline")
    public ResponseEntity<ApiResponse<List<TimelineEventDTO>>> getTimeline(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(timelineService.getPatientTimeline(id, from, to)));
    }

    @GetMapping("/{id}/lab-trends")
    @Operation(summary = "Get lab trend data for a specific observation type")
    public ResponseEntity<ApiResponse<LabTrendDTO>> getLabTrend(
            @PathVariable Long id,
            @RequestParam String observationName) {
        return ResponseEntity.ok(ApiResponse.success(labTrendService.getLabTrend(id, observationName)));
    }

    @GetMapping("/{id}/lab-types")
    @Operation(summary = "Get available lab test types for this patient")
    public ResponseEntity<ApiResponse<List<String>>> getLabTypes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(labTrendService.getAvailableLabTypes(id)));
    }

    @GetMapping("/{id}/contradictions")
    @Operation(summary = "Get detected contradictions in patient records")
    public ResponseEntity<ApiResponse<List<ContradictionDTO>>> getContradictions(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(contradictionService.getContradictions(id)));
    }

    @PostMapping("/{id}/contradictions/detect")
    @Operation(summary = "Run contradiction detection for a patient")
    public ResponseEntity<ApiResponse<List<ContradictionDTO>>> detectContradictions(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(contradictionService.detectAndSaveContradictions(id)));
    }

    @GetMapping("/{id}/documents")
    @Operation(summary = "Get patient uploaded documents")
    public ResponseEntity<ApiResponse<List<MedicalDocumentDTO>>> getDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getPatientDocuments(id)));
    }

    @PostMapping("/{id}/documents/upload")
    @Operation(summary = "Upload a clinical document (PDF or text)")
    public ResponseEntity<ApiResponse<MedicalDocumentDTO>> uploadDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate documentDate) {
        MedicalDocumentDTO doc = documentService.uploadDocument(id, file, documentType, documentDate);
        return ResponseEntity.ok(ApiResponse.success(doc, "Document uploaded successfully. Processing started."));
    }

    @GetMapping("/{id}/documents/{docId}")
    @Operation(summary = "Get a specific document detail")
    public ResponseEntity<ApiResponse<MedicalDocumentDTO>> getDocument(
            @PathVariable Long id,
            @PathVariable Long docId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getDocumentById(docId, id)));
    }

    @PostMapping("/{id}/evidence/build")
    @Operation(summary = "Build/rebuild evidence chunks for RAG (run after import)")
    public ResponseEntity<ApiResponse<Integer>> buildEvidence(@PathVariable Long id) {
        List<EvidenceDTO> chunks = evidenceService.buildAndStoreEvidenceChunks(id);
        return ResponseEntity.ok(ApiResponse.success(chunks.size(), "Built " + chunks.size() + " evidence chunks"));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get complete patient history (alias for overview)")
    public ResponseEntity<ApiResponse<PatientOverviewDTO>> getHistory(@PathVariable Long id) {
        PatientOverviewDTO overview = patientService.getPatientOverview(id);
        return ResponseEntity.ok(ApiResponse.success(overview));
    }
}
