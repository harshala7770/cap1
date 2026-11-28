package com.clinicqa.evidence;

import com.clinicqa.dto.ContradictionDTO;
import com.clinicqa.dto.EvidenceDTO;
import com.clinicqa.entity.*;
import com.clinicqa.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class EvidenceAndContradictionServiceTest {

    @Autowired EvidenceService evidenceService;
    @Autowired ContradictionService contradictionService;
    @Autowired PatientRepository patientRepository;
    @Autowired MedicationRepository medicationRepository;
    @Autowired AllergyRepository allergyRepository;
    @Autowired ConditionRepository conditionRepository;
    @Autowired ObservationRepository observationRepository;
    @Autowired EvidenceChunkRepository evidenceChunkRepository;

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = patientRepository.save(Patient.builder()
            .syntheaId("EVID-TEST-001")
            .firstName("Evidence").lastName("Test")
            .birthDate(LocalDate.of(1975, 6, 1))
            .build());
    }

    @Test
    void testBuildEvidenceChunks_includesAllRecordTypes() {
        conditionRepository.save(Condition.builder()
            .patient(patient).conditionDescription("Diabetes")
            .snomedCode("44054006").startDate(LocalDate.of(2020, 1, 1)).status("active").build());
        medicationRepository.save(Medication.builder()
            .patient(patient).medicationDescription("Metformin")
            .rxnormCode("860975").startDate(LocalDate.of(2020, 2, 1)).status("active").build());
        allergyRepository.save(Allergy.builder()
            .patient(patient).allergyDescription("Penicillin")
            .snomedCode("372687004").startDate(LocalDate.of(2010, 1, 1)).status("active").build());

        List<EvidenceDTO> chunks = evidenceService.buildAndStoreEvidenceChunks(patient.getId());

        assertThat(chunks).isNotEmpty();
        assertThat(chunks.stream().anyMatch(c -> c.getRecordType().equals("CONDITION"))).isTrue();
        assertThat(chunks.stream().anyMatch(c -> c.getRecordType().equals("MEDICATION"))).isTrue();
        assertThat(chunks.stream().anyMatch(c -> c.getRecordType().equals("ALLERGY"))).isTrue();
    }

    @Test
    void testEvidenceVerification_belongsToCorrectPatient() {
        Patient otherPatient = patientRepository.save(Patient.builder()
            .syntheaId("EVID-TEST-002").firstName("Other").lastName("Test")
            .birthDate(LocalDate.of(1980, 1, 1)).build());

        conditionRepository.save(Condition.builder()
            .patient(patient).conditionDescription("Test Condition")
            .snomedCode("99999").startDate(LocalDate.of(2020, 1, 1)).status("active").build());

        List<EvidenceDTO> chunks = evidenceService.buildAndStoreEvidenceChunks(patient.getId());
        assertThat(chunks).isNotEmpty();

        Long evidenceId = chunks.get(0).getId();
        // Should be true for correct patient
        assertThat(evidenceService.verifyEvidenceBelongsToPatient(evidenceId, patient.getId())).isTrue();
        // Should be false for wrong patient
        assertThat(evidenceService.verifyEvidenceBelongsToPatient(evidenceId, otherPatient.getId())).isFalse();
    }

    @Test
    void testEvidenceKeywordSearch_findsRelevantChunks() {
        conditionRepository.save(Condition.builder()
            .patient(patient).conditionDescription("Type 2 Diabetes Mellitus")
            .snomedCode("44054006").startDate(LocalDate.of(2020, 1, 1)).status("active").build());

        evidenceService.buildAndStoreEvidenceChunks(patient.getId());

        List<EvidenceDTO> results = evidenceService.searchEvidenceByKeyword(patient.getId(), "Diabetes");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getChunkText()).containsIgnoringCase("Diabetes");
    }

    @Test
    void testContradictionDetection_duplicateActiveMedication() {
        // Add same RxNorm code as active twice
        medicationRepository.save(Medication.builder()
            .patient(patient).rxnormCode("860975")
            .medicationDescription("Metformin 500mg").status("active")
            .startDate(LocalDate.of(2020, 1, 1)).build());
        medicationRepository.save(Medication.builder()
            .patient(patient).rxnormCode("860975")
            .medicationDescription("Metformin 500mg").status("active")
            .startDate(LocalDate.of(2021, 6, 1)).build());

        List<ContradictionDTO> contradictions = contradictionService.detectAndSaveContradictions(patient.getId());
        assertThat(contradictions).isNotEmpty();
        assertThat(contradictions.get(0).getConflictCategory()).isEqualTo("DUPLICATE_ACTIVE_MEDICATION");
    }

    @Test
    void testContradictionDetection_noFalsePositives_stoppedMedication() {
        // Active medication followed by stopped one - should NOT be a contradiction
        medicationRepository.save(Medication.builder()
            .patient(patient).rxnormCode("314076")
            .medicationDescription("Lisinopril").status("stopped")
            .startDate(LocalDate.of(2018, 1, 1))
            .stopDate(LocalDate.of(2020, 1, 1)).build());
        medicationRepository.save(Medication.builder()
            .patient(patient).rxnormCode("314076")
            .medicationDescription("Lisinopril").status("active")
            .startDate(LocalDate.of(2021, 1, 1)).build());

        List<ContradictionDTO> contradictions = contradictionService.detectAndSaveContradictions(patient.getId());
        // No duplication contradiction since one is stopped and one is active
        assertThat(contradictions.stream()
            .filter(c -> c.getConflictCategory().equals("DUPLICATE_ACTIVE_MEDICATION"))
            .count()).isEqualTo(0);
    }
}
