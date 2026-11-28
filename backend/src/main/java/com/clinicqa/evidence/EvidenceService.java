package com.clinicqa.evidence;

import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.entity.EvidenceChunk;
import com.clinicqa.entity.Patient;
import com.clinicqa.exception.ResourceNotFoundException;
import com.clinicqa.repository.*;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EvidenceService {

    private final EvidenceChunkRepository evidenceChunkRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final ProcedureRepository procedureRepository;
    private final AllergyRepository allergyRepository;
    private final EncounterRepository encounterRepository;
    private final PatientService patientService;

    /**
     * Retrieves a single evidence chunk, asserting it belongs to the given patient.
     */
    public EvidenceDTO getEvidenceById(Long evidenceId, Long patientId) {
        patientService.validatePatientExists(patientId);
        EvidenceChunk chunk = evidenceChunkRepository.findByIdAndPatientId(evidenceId, patientId)
            .orElseThrow(() -> new ResourceNotFoundException("Evidence chunk not found for this patient"));
        return toDTO(chunk);
    }

    /**
     * Retrieves a single evidence chunk by its own ID (admin/internal use).
     */
    public EvidenceDTO getEvidenceById(Long evidenceId) {
        EvidenceChunk chunk = evidenceChunkRepository.findById(evidenceId)
            .orElseThrow(() -> new ResourceNotFoundException("Evidence", evidenceId));
        return toDTO(chunk);
    }

    /**
     * Builds human-readable {@link EvidenceChunk} records from every clinical entity
     * associated with the patient and persists them for downstream vector indexing or
     * keyword search.
     *
     * @param patientId the patient whose records should be indexed
     * @return list of persisted evidence chunks as DTOs
     */
    @Transactional
    public List<EvidenceDTO> buildAndStoreEvidenceChunks(Long patientId) {
        Patient patient = patientService.findPatientOrThrow(patientId);
        List<EvidenceChunk> chunks = new ArrayList<>();

        // --- Conditions ---
        conditionRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(c -> {
            String text = "Diagnosis: " + c.getConditionDescription() +
                (c.getStartDate() != null ? " (started " + c.getStartDate() + ")" : "") +
                (c.getStopDate() != null ? " (resolved " + c.getStopDate() + ")" : "") +
                " Status: " + c.getStatus();
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("CONDITION").sourceRecordId(c.getId())
                .recordDate(c.getStartDate()).build());
        });

        // --- Medications ---
        medicationRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(m -> {
            String text = "Medication: " + m.getMedicationDescription() +
                (m.getStartDate() != null ? " (started " + m.getStartDate() + ")" : "") +
                (m.getStopDate() != null ? " (stopped " + m.getStopDate() + ")" : "") +
                " Status: " + m.getStatus() +
                (m.getReasonDescription() != null ? " Reason: " + m.getReasonDescription() : "");
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("MEDICATION").sourceRecordId(m.getId())
                .recordDate(m.getStartDate()).build());
        });

        // --- Observations ---
        observationRepository.findByPatientIdOrderByObservationDateDesc(patientId).forEach(o -> {
            String text = "Lab/Observation: " + o.getObservationDescription() +
                " = " + o.getObservationValue() +
                (o.getUnit() != null ? " " + o.getUnit() : "") +
                (o.getObservationDate() != null ? " on " + o.getObservationDate().toLocalDate() : "");
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("OBSERVATION").sourceRecordId(o.getId())
                .clinicalValue(o.getObservationValue()).unit(o.getUnit())
                .recordDate(o.getObservationDate() != null ? o.getObservationDate().toLocalDate() : null)
                .build());
        });

        // --- Allergies ---
        allergyRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(a -> {
            String text = "Allergy: " + a.getAllergyDescription() +
                (a.getReactionDescription() != null ? " Reaction: " + a.getReactionDescription() : "") +
                (a.getSeverity() != null ? " Severity: " + a.getSeverity() : "");
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("ALLERGY").sourceRecordId(a.getId())
                .recordDate(a.getStartDate()).build());
        });

        // --- Procedures ---
        procedureRepository.findByPatientIdOrderByProcedureDateDesc(patientId).forEach(p -> {
            String text = "Procedure: " + p.getProcedureDescription() +
                (p.getProcedureDate() != null ? " on " + p.getProcedureDate() : "") +
                (p.getReasonDescription() != null ? " Reason: " + p.getReasonDescription() : "");
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("PROCEDURE").sourceRecordId(p.getId())
                .recordDate(p.getProcedureDate()).build());
        });

        // --- Encounters ---
        encounterRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(e -> {
            String text = "Encounter: " + e.getEncounterClass() + " - " + e.getEncounterDescription() +
                (e.getStartDate() != null ? " on " + e.getStartDate().toLocalDate() : "") +
                (e.getReasonDescription() != null ? " Reason: " + e.getReasonDescription() : "");
            chunks.add(EvidenceChunk.builder()
                .patient(patient).chunkText(text)
                .recordType("ENCOUNTER").sourceRecordId(e.getId())
                .recordDate(e.getStartDate() != null ? e.getStartDate().toLocalDate() : null)
                .build());
        });

        evidenceChunkRepository.saveAll(chunks);
        log.info("Built {} evidence chunks for patient {}", chunks.size(), patientId);
        return chunks.stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * Full-text keyword search within a patient's evidence chunks.
     */
    public List<EvidenceDTO> searchEvidenceByKeyword(Long patientId, String keyword) {
        patientService.validatePatientExists(patientId);
        return evidenceChunkRepository.searchByPatientIdAndKeyword(patientId, keyword)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * Returns all evidence chunks for a patient.
     */
    public List<EvidenceDTO> getPatientEvidence(Long patientId) {
        patientService.validatePatientExists(patientId);
        return evidenceChunkRepository.findByPatientId(patientId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * Checks whether a given evidence chunk belongs to the specified patient.
     */
    public boolean verifyEvidenceBelongsToPatient(Long evidenceId, Long patientId) {
        return evidenceChunkRepository.existsByPatientIdAndId(patientId, evidenceId);
    }

    // ---- Mapper ----

    public EvidenceDTO toDTO(EvidenceChunk chunk) {
        return EvidenceDTO.builder()
            .id(chunk.getId())
            .patientId(chunk.getPatient().getId())
            .recordType(chunk.getRecordType())
            .sourceRecordId(chunk.getSourceRecordId())
            .sourceDocumentName(chunk.getSourceDocumentName())
            .chunkText(chunk.getChunkText())
            .clinicalValue(chunk.getClinicalValue())
            .unit(chunk.getUnit())
            .recordDate(chunk.getRecordDate())
            .relevanceScore(chunk.getRelevanceScore())
            .build();
    }
}
