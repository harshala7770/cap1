package com.clinicqa.controller;

import com.clinicqa.dto.*;
import com.clinicqa.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Patient management and clinical record endpoints")
public class PatientController {

    private final PatientService patientService;

    @GetMapping
    @Operation(summary = "List all patients (paginated)")
    public ResponseEntity<ApiResponse<Page<PatientDTO>>> getAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {

        Page<PatientDTO> patients = search != null && !search.isBlank()
            ? patientService.searchPatients(search, PageRequest.of(page, size))
            : patientService.getAllPatients(PageRequest.of(page, size));

        return ResponseEntity.ok(ApiResponse.success(patients));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get patient by ID")
    public ResponseEntity<ApiResponse<PatientDTO>> getPatient(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(id)));
    }

    @GetMapping("/{id}/overview")
    @Operation(summary = "Get patient overview with counts and active records")
    public ResponseEntity<ApiResponse<PatientOverviewDTO>> getPatientOverview(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientOverview(id)));
    }

    @GetMapping("/{id}/encounters")
    @Operation(summary = "Get patient encounters (paginated)")
    public ResponseEntity<ApiResponse<Page<EncounterDTO>>> getEncounters(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            patientService.getPatientEncounters(id, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}/conditions")
    @Operation(summary = "Get patient conditions/diagnoses (paginated)")
    public ResponseEntity<ApiResponse<Page<ConditionDTO>>> getConditions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            patientService.getPatientConditions(id, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}/medications")
    @Operation(summary = "Get patient medications (paginated)")
    public ResponseEntity<ApiResponse<Page<MedicationDTO>>> getMedications(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            patientService.getPatientMedications(id, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}/observations")
    @Operation(summary = "Get patient observations and lab results (paginated)")
    public ResponseEntity<ApiResponse<Page<ObservationDTO>>> getObservations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            patientService.getPatientObservations(id, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}/procedures")
    @Operation(summary = "Get patient procedures (paginated)")
    public ResponseEntity<ApiResponse<Page<ProcedureDTO>>> getProcedures(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            patientService.getPatientProcedures(id, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}/allergies")
    @Operation(summary = "Get patient allergies")
    public ResponseEntity<ApiResponse<List<AllergyDTO>>> getAllergies(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientAllergies(id)));
    }

    @GetMapping("/{id}/observation-types")
    @Operation(summary = "Get list of distinct observation/lab test types for this patient")
    public ResponseEntity<ApiResponse<List<String>>> getObservationTypes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getDistinctObservationTypes(id)));
    }
}
