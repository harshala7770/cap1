package com.clinicqa.service;

import com.clinicqa.dto.*;
import com.clinicqa.entity.*;
import com.clinicqa.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class PatientServiceTest {

    @Autowired PatientService patientService;
    @Autowired PatientRepository patientRepository;
    @Autowired ConditionRepository conditionRepository;
    @Autowired MedicationRepository medicationRepository;
    @Autowired EncounterRepository encounterRepository;
    @Autowired ObservationRepository observationRepository;
    @Autowired AllergyRepository allergyRepository;
    @Autowired ProcedureRepository procedureRepository;

    private Patient testPatient;

    @BeforeEach
    void setUp() {
        testPatient = Patient.builder()
            .syntheaId("TEST-001")
            .firstName("Test").lastName("Patient")
            .birthDate(LocalDate.of(1980, 5, 15))
            .gender("M").race("White")
            .city("Boston").state("MA")
            .build();
        testPatient = patientRepository.save(testPatient);
    }

    @Test
    void testGetPatientById_returnsCorrectPatient() {
        PatientDTO result = patientService.getPatientById(testPatient.getId());
        assertThat(result.getId()).isEqualTo(testPatient.getId());
        assertThat(result.getFirstName()).isEqualTo("Test");
        assertThat(result.getLastName()).isEqualTo("Patient");
        assertThat(result.getSyntheaId()).isEqualTo("TEST-001");
    }

    @Test
    void testGetPatientById_notFound_throwsException() {
        assertThatThrownBy(() -> patientService.getPatientById(99999L))
            .isInstanceOf(com.clinicqa.exception.ResourceNotFoundException.class);
    }

    @Test
    void testSearchPatients_findsByLastName() {
        Page<PatientDTO> results = patientService.searchPatients("Patient", PageRequest.of(0, 10));
        assertThat(results.getContent()).isNotEmpty();
        assertThat(results.getContent().get(0).getLastName()).isEqualTo("Patient");
    }

    @Test
    void testPatientOverview_correctCounts() {
        // Add some records
        conditionRepository.save(Condition.builder()
            .patient(testPatient)
            .conditionDescription("Diabetes").snomedCode("44054006")
            .startDate(LocalDate.of(2020, 1, 1)).status("active").build());
        conditionRepository.save(Condition.builder()
            .patient(testPatient)
            .conditionDescription("Hypertension").snomedCode("59621000")
            .startDate(LocalDate.of(2021, 1, 1)).status("active").build());
        medicationRepository.save(Medication.builder()
            .patient(testPatient)
            .medicationDescription("Metformin").rxnormCode("860975")
            .startDate(LocalDate.of(2020, 1, 1)).status("active").build());

        PatientOverviewDTO overview = patientService.getPatientOverview(testPatient.getId());
        assertThat(overview.getConditionCount()).isEqualTo(2);
        assertThat(overview.getMedicationCount()).isEqualTo(1);
        assertThat(overview.getPatient().getId()).isEqualTo(testPatient.getId());
    }

    @Test
    void testPatientIsolation_cannotAccessOtherPatientData() {
        // Create a second patient
        Patient otherPatient = patientRepository.save(Patient.builder()
            .syntheaId("TEST-002")
            .firstName("Other").lastName("Patient")
            .birthDate(LocalDate.of(1990, 1, 1))
            .build());

        // Add a condition to the other patient
        conditionRepository.save(Condition.builder()
            .patient(otherPatient)
            .conditionDescription("Secret Condition").snomedCode("12345")
            .startDate(LocalDate.of(2020, 1, 1)).status("active").build());

        // Querying first patient's conditions should NOT include other patient's data
        Page<ConditionDTO> conditions = patientService.getPatientConditions(
            testPatient.getId(), PageRequest.of(0, 100));
        assertThat(conditions.getContent()).noneMatch(c -> c.getConditionDescription().equals("Secret Condition"));
    }

    @Test
    void testGetPatientObservations_returnsOnlyPatientData() {
        observationRepository.save(Observation.builder()
            .patient(testPatient)
            .observationDescription("Blood Glucose")
            .observationValue("120").observationValueNumeric(120.0)
            .unit("mg/dL").observationDate(LocalDateTime.now()).build());

        Page<ObservationDTO> obs = patientService.getPatientObservations(testPatient.getId(), PageRequest.of(0, 10));
        assertThat(obs.getContent()).isNotEmpty();
        assertThat(obs.getContent().get(0).getPatientId()).isEqualTo(testPatient.getId());
    }

    @Test
    void testGetAllPatients_returnsPaginated() {
        Page<PatientDTO> all = patientService.getAllPatients(PageRequest.of(0, 100));
        assertThat(all.getContent()).isNotEmpty();
        assertThat(all.getContent().stream()
            .anyMatch(p -> p.getSyntheaId().equals("TEST-001"))).isTrue();
    }
}
