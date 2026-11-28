package com.clinicqa.analytics;

import com.clinicqa.dto.LabTrendDTO;
import com.clinicqa.entity.Observation;
import com.clinicqa.entity.Patient;
import com.clinicqa.repository.ObservationRepository;
import com.clinicqa.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class LabTrendServiceTest {

    @Autowired LabTrendService labTrendService;
    @Autowired PatientRepository patientRepository;
    @Autowired ObservationRepository observationRepository;

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = patientRepository.save(Patient.builder()
            .syntheaId("TREND-TEST-001")
            .firstName("Trend").lastName("Test")
            .birthDate(LocalDate.of(1980, 1, 1))
            .build());
    }

    @Test
    void testLabTrend_insufficientData_singleMeasurement() {
        observationRepository.save(Observation.builder()
            .patient(patient)
            .observationDescription("HbA1c")
            .observationValue("7.2").observationValueNumeric(7.2)
            .unit("%")
            .observationDate(LocalDateTime.of(2022, 1, 1, 10, 0))
            .build());

        LabTrendDTO result = labTrendService.getLabTrend(patient.getId(), "HbA1c");
        assertThat(result.getHasTrend()).isFalse();
        assertThat(result.getTrend()).isEqualTo("INSUFFICIENT_DATA");
    }

    @Test
    void testLabTrend_increasingTrend() {
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("HbA1c")
            .observationValue("6.5").observationValueNumeric(6.5).unit("%")
            .observationDate(LocalDateTime.of(2020, 1, 1, 10, 0)).build());
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("HbA1c")
            .observationValue("7.2").observationValueNumeric(7.2).unit("%")
            .observationDate(LocalDateTime.of(2021, 1, 1, 10, 0)).build());
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("HbA1c")
            .observationValue("7.8").observationValueNumeric(7.8).unit("%")
            .observationDate(LocalDateTime.of(2022, 1, 1, 10, 0)).build());

        LabTrendDTO result = labTrendService.getLabTrend(patient.getId(), "HbA1c");
        assertThat(result.getHasTrend()).isTrue();
        assertThat(result.getTrend()).isEqualTo("INCREASING");
        assertThat(result.getFirstValue()).isEqualTo(6.5);
        assertThat(result.getLastValue()).isEqualTo(7.8);
        assertThat(result.getAbsoluteChange()).isCloseTo(1.3, within(0.01));
        assertThat(result.getDataPoints()).hasSize(3);
    }

    @Test
    void testLabTrend_decreasingTrend() {
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("Glucose")
            .observationValue("140").observationValueNumeric(140.0).unit("mg/dL")
            .observationDate(LocalDateTime.of(2020, 1, 1, 10, 0)).build());
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("Glucose")
            .observationValue("115").observationValueNumeric(115.0).unit("mg/dL")
            .observationDate(LocalDateTime.of(2022, 1, 1, 10, 0)).build());

        LabTrendDTO result = labTrendService.getLabTrend(patient.getId(), "Glucose");
        assertThat(result.getTrend()).isEqualTo("DECREASING");
        assertThat(result.getAbsoluteChange()).isNegative();
    }

    @Test
    void testLabTrend_noDataFound() {
        LabTrendDTO result = labTrendService.getLabTrend(patient.getId(), "NonExistentTest");
        assertThat(result.getHasTrend()).isFalse();
        assertThat(result.getMessage()).contains("No measurements found");
    }

    @Test
    void testLabTrend_percentageChange_calculated() {
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("Test")
            .observationValue("100").observationValueNumeric(100.0).unit("mg/dL")
            .observationDate(LocalDateTime.of(2020, 1, 1, 10, 0)).build());
        observationRepository.save(Observation.builder()
            .patient(patient).observationDescription("Test")
            .observationValue("150").observationValueNumeric(150.0).unit("mg/dL")
            .observationDate(LocalDateTime.of(2022, 1, 1, 10, 0)).build());

        LabTrendDTO result = labTrendService.getLabTrend(patient.getId(), "Test");
        assertThat(result.getPercentageChange()).isCloseTo(50.0, within(0.01));
    }
}
