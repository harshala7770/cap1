package com.clinicqa.importdata;

import com.clinicqa.entity.*;
import com.clinicqa.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DemoDataLoader - Loads a small clearly-labeled synthetic demonstration dataset.
 * ONLY runs if no patients exist and is clearly labeled as DEMO data.
 * This data is NOT from the real Synthea dataset.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DemoDataLoader {

    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final ProcedureRepository procedureRepository;
    private final AllergyRepository allergyRepository;

    @Bean
    @Transactional
    public CommandLineRunner loadDemoData() {
        return args -> {
            if (patientRepository.count() > 0) {
                log.info("Database already has {} patient(s). Skipping demo data load.", patientRepository.count());
                return;
            }

            log.info("=== Loading DEMO data (clearly labeled synthetic data, NOT real Synthea) ===");

            // --- DEMO PATIENT 1 ---
            Patient p1 = Patient.builder()
                .syntheaId("DEMO-001")
                .firstName("Alice").lastName("Demo")
                .birthDate(LocalDate.of(1965, 3, 15))
                .gender("F").race("White").ethnicity("Non-Hispanic")
                .address("123 Demo St").city("Demo City").state("MA").zip("02101")
                .maritalStatus("M")
                .income(BigDecimal.valueOf(55000))
                .build();
            p1 = patientRepository.save(p1);

            // Encounters
            Encounter e1 = Encounter.builder().syntheaId("DEMO-ENC-001").patient(p1)
                .encounterClass("ambulatory").encounterDescription("DEMO Annual Wellness Visit")
                .startDate(LocalDateTime.of(2020, 1, 15, 9, 0))
                .stopDate(LocalDateTime.of(2020, 1, 15, 10, 0))
                .organization("Demo Clinic").provider("Dr. Demo")
                .totalClaimCost(BigDecimal.valueOf(250.00))
                .build();
            e1 = encounterRepository.save(e1);

            Encounter e2 = Encounter.builder().syntheaId("DEMO-ENC-002").patient(p1)
                .encounterClass("ambulatory").encounterDescription("DEMO Diabetes Follow-up")
                .startDate(LocalDateTime.of(2021, 6, 20, 14, 0))
                .stopDate(LocalDateTime.of(2021, 6, 20, 15, 0))
                .organization("Demo Clinic").provider("Dr. Demo")
                .totalClaimCost(BigDecimal.valueOf(180.00))
                .build();
            e2 = encounterRepository.save(e2);

            Encounter e3 = Encounter.builder().syntheaId("DEMO-ENC-003").patient(p1)
                .encounterClass("ambulatory").encounterDescription("DEMO Hypertension Check")
                .startDate(LocalDateTime.of(2022, 9, 10, 11, 0))
                .stopDate(LocalDateTime.of(2022, 9, 10, 11, 30))
                .organization("Demo Clinic").provider("Dr. Demo")
                .totalClaimCost(BigDecimal.valueOf(150.00))
                .build();
            e3 = encounterRepository.save(e3);

            // Conditions
            conditionRepository.save(Condition.builder().patient(p1).encounter(e1)
                .snomedCode("44054006").conditionDescription("[DEMO] Type 2 Diabetes Mellitus")
                .startDate(LocalDate.of(2018, 5, 1)).status("active").build());
            conditionRepository.save(Condition.builder().patient(p1).encounter(e3)
                .snomedCode("59621000").conditionDescription("[DEMO] Essential Hypertension")
                .startDate(LocalDate.of(2019, 8, 15)).status("active").build());
            conditionRepository.save(Condition.builder().patient(p1).encounter(e1)
                .snomedCode("40930008").conditionDescription("[DEMO] Hypothyroidism")
                .startDate(LocalDate.of(2015, 2, 20)).status("active").build());
            conditionRepository.save(Condition.builder().patient(p1)
                .snomedCode("195662009").conditionDescription("[DEMO] Acute Viral Sinusitis")
                .startDate(LocalDate.of(2021, 1, 10)).stopDate(LocalDate.of(2021, 1, 25))
                .status("resolved").build());

            // Medications
            medicationRepository.save(Medication.builder().patient(p1).encounter(e1)
                .rxnormCode("860975").medicationDescription("[DEMO] Metformin 500 MG Oral Tablet")
                .startDate(LocalDate.of(2018, 5, 1)).status("active")
                .reasonDescription("Type 2 Diabetes Mellitus")
                .totalCost(BigDecimal.valueOf(42.50)).build());
            medicationRepository.save(Medication.builder().patient(p1).encounter(e3)
                .rxnormCode("314076").medicationDescription("[DEMO] Lisinopril 10 MG Oral Tablet")
                .startDate(LocalDate.of(2019, 8, 15)).status("active")
                .reasonDescription("Essential Hypertension")
                .totalCost(BigDecimal.valueOf(18.00)).build());
            medicationRepository.save(Medication.builder().patient(p1)
                .rxnormCode("966571").medicationDescription("[DEMO] Levothyroxine 50 MCG Oral Tablet")
                .startDate(LocalDate.of(2015, 2, 20)).status("active")
                .reasonDescription("Hypothyroidism")
                .totalCost(BigDecimal.valueOf(22.00)).build());
            medicationRepository.save(Medication.builder().patient(p1)
                .rxnormCode("197320").medicationDescription("[DEMO] Amoxicillin 500 MG Oral Tablet")
                .startDate(LocalDate.of(2021, 1, 10)).stopDate(LocalDate.of(2021, 1, 20)).status("stopped")
                .reasonDescription("Acute Viral Sinusitis")
                .totalCost(BigDecimal.valueOf(15.00)).build());

            // Observations (HbA1c trend)
            observationRepository.save(Observation.builder().patient(p1).encounter(e1)
                .loincCode("4548-4").observationDescription("[DEMO] Hemoglobin A1c/Hemoglobin.total in Blood")
                .observationValue("7.2").observationValueNumeric(7.2).unit("%")
                .observationDate(LocalDateTime.of(2020, 1, 15, 9, 30)).build());
            observationRepository.save(Observation.builder().patient(p1).encounter(e2)
                .loincCode("4548-4").observationDescription("[DEMO] Hemoglobin A1c/Hemoglobin.total in Blood")
                .observationValue("7.8").observationValueNumeric(7.8).unit("%")
                .observationDate(LocalDateTime.of(2021, 6, 20, 14, 30)).isAbnormal(true).build());
            observationRepository.save(Observation.builder().patient(p1)
                .loincCode("4548-4").observationDescription("[DEMO] Hemoglobin A1c/Hemoglobin.total in Blood")
                .observationValue("7.0").observationValueNumeric(7.0).unit("%")
                .observationDate(LocalDateTime.of(2022, 12, 1, 10, 0)).build());

            // Blood pressure observations
            observationRepository.save(Observation.builder().patient(p1).encounter(e3)
                .loincCode("8480-6").observationDescription("[DEMO] Systolic Blood Pressure")
                .observationValue("145").observationValueNumeric(145.0).unit("mm[Hg]")
                .observationDate(LocalDateTime.of(2022, 9, 10, 11, 10)).isAbnormal(true).build());
            observationRepository.save(Observation.builder().patient(p1)
                .loincCode("8480-6").observationDescription("[DEMO] Systolic Blood Pressure")
                .observationValue("132").observationValueNumeric(132.0).unit("mm[Hg]")
                .observationDate(LocalDateTime.of(2023, 3, 20, 10, 0)).build());

            // Glucose
            observationRepository.save(Observation.builder().patient(p1).encounter(e1)
                .loincCode("2345-7").observationDescription("[DEMO] Glucose [Mass/volume] in Blood")
                .observationValue("126").observationValueNumeric(126.0).unit("mg/dL")
                .observationDate(LocalDateTime.of(2020, 1, 15, 9, 30)).isAbnormal(true).build());
            observationRepository.save(Observation.builder().patient(p1)
                .loincCode("2345-7").observationDescription("[DEMO] Glucose [Mass/volume] in Blood")
                .observationValue("115").observationValueNumeric(115.0).unit("mg/dL")
                .observationDate(LocalDateTime.of(2022, 12, 1, 10, 0)).build());

            // Procedure
            procedureRepository.save(Procedure.builder().patient(p1).encounter(e1)
                .snomedCode("73761001").procedureDescription("[DEMO] Colonoscopy")
                .procedureDate(LocalDate.of(2020, 1, 15)).baseCost(BigDecimal.valueOf(1200.00))
                .reasonDescription("Preventive screening").build());

            // Allergy
            allergyRepository.save(Allergy.builder().patient(p1)
                .snomedCode("372687004").allergyDescription("[DEMO] Penicillin")
                .allergyType("allergy").category("medication")
                .reactionDescription("Hives").severity("moderate")
                .startDate(LocalDate.of(2010, 3, 1)).status("active").build());

            // --- DEMO PATIENT 2 ---
            Patient p2 = Patient.builder()
                .syntheaId("DEMO-002")
                .firstName("Bob").lastName("Demo")
                .birthDate(LocalDate.of(1980, 7, 22))
                .gender("M").race("Black or African American").ethnicity("Non-Hispanic")
                .address("456 Sample Ave").city("Demo City").state("MA").zip("02101")
                .maritalStatus("S")
                .income(BigDecimal.valueOf(72000))
                .build();
            p2 = patientRepository.save(p2);

            Encounter e4 = Encounter.builder().syntheaId("DEMO-ENC-004").patient(p2)
                .encounterClass("emergency").encounterDescription("DEMO Emergency Visit")
                .startDate(LocalDateTime.of(2021, 11, 5, 22, 0))
                .stopDate(LocalDateTime.of(2021, 11, 6, 2, 0))
                .organization("Demo Hospital").provider("Dr. Emergency")
                .totalClaimCost(BigDecimal.valueOf(3200.00)).build();
            e4 = encounterRepository.save(e4);

            conditionRepository.save(Condition.builder().patient(p2).encounter(e4)
                .snomedCode("195967001").conditionDescription("[DEMO] Asthma")
                .startDate(LocalDate.of(2010, 4, 10)).status("active").build());
            conditionRepository.save(Condition.builder().patient(p2).encounter(e4)
                .snomedCode("13645005").conditionDescription("[DEMO] Chronic Obstructive Pulmonary Disease (COPD)")
                .startDate(LocalDate.of(2019, 7, 1)).status("active").build());

            medicationRepository.save(Medication.builder().patient(p2)
                .rxnormCode("746763").medicationDescription("[DEMO] Albuterol 0.83 MG/ML Inhalation Solution")
                .startDate(LocalDate.of(2010, 4, 15)).status("active")
                .reasonDescription("Asthma").totalCost(BigDecimal.valueOf(55.00)).build());

            observationRepository.save(Observation.builder().patient(p2).encounter(e4)
                .loincCode("19926-5").observationDescription("[DEMO] FEV1/FVC")
                .observationValue("0.65").observationValueNumeric(0.65).unit("ratio")
                .observationDate(LocalDateTime.of(2021, 11, 5, 22, 30)).isAbnormal(true).build());

            allergyRepository.save(Allergy.builder().patient(p2)
                .snomedCode("406455002").allergyDescription("[DEMO] Tree pollen")
                .allergyType("allergy").category("environment")
                .reactionDescription("Rhinitis").severity("mild")
                .startDate(LocalDate.of(2008, 5, 1)).status("active").build());

            log.info("=== DEMO data loaded: 2 patients, encounters, conditions, medications, observations, procedures, allergies ===");
            log.info("=== NOTE: This is SYNTHETIC DEMO data, NOT real Synthea dataset records ===");
        };
    }
}
