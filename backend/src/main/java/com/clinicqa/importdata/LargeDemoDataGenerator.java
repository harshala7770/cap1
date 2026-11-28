package com.clinicqa.importdata;

import com.clinicqa.entity.*;
import com.clinicqa.evidence.EvidenceService;
import com.clinicqa.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates 250 synthetic demo patients at startup if fewer than 50 exist.
 * Each patient has realistic conditions, medications, observations, allergies,
 * procedures, and encounters — varied enough for meaningful Q&A testing.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(10)
public class LargeDemoDataGenerator implements CommandLineRunner {

    private final PatientRepository patientRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final AllergyRepository allergyRepository;
    private final ProcedureRepository procedureRepository;
    private final EncounterRepository encounterRepository;
    private final EvidenceService evidenceService;

    private final Random rng = new Random(42L);

    // ── Name pools ───────────────────────────────────────────────────────────────
    private static final String[] FIRST_MALE = {
        "James","John","Robert","Michael","William","David","Richard","Joseph",
        "Thomas","Charles","Christopher","Daniel","Matthew","Anthony","Mark",
        "Donald","Steven","Paul","Andrew","Kenneth","George","Joshua","Kevin",
        "Brian","Edward","Ronald","Timothy","Jason","Jeffrey","Ryan",
        "Arjun","Rahul","Vikram","Suresh","Ramesh","Anil","Pradeep","Ravi",
        "Sanjay","Ajay","Amit","Nikhil","Deepak","Rohit","Kartik"
    };
    private static final String[] FIRST_FEMALE = {
        "Mary","Patricia","Jennifer","Linda","Barbara","Elizabeth","Susan",
        "Jessica","Sarah","Karen","Lisa","Nancy","Betty","Margaret","Sandra",
        "Ashley","Dorothy","Kimberly","Emily","Donna","Michelle","Carol",
        "Amanda","Melissa","Deborah","Stephanie","Rebecca","Sharon","Laura","Cynthia",
        "Priya","Anjali","Kavitha","Lakshmi","Meena","Sunita","Rekha","Pooja",
        "Divya","Ananya","Sanjana","Lavanya","Nisha","Deepa","Sowmya"
    };
    private static final String[] LAST_NAMES = {
        "Smith","Johnson","Williams","Brown","Jones","Garcia","Miller","Davis",
        "Rodriguez","Martinez","Hernandez","Lopez","Gonzalez","Wilson","Anderson",
        "Thomas","Taylor","Moore","Jackson","Martin","Lee","Perez","Thompson",
        "White","Harris","Sanchez","Clark","Ramirez","Lewis","Robinson",
        "Kumar","Patel","Shah","Sharma","Reddy","Nair","Pillai","Rao",
        "Iyer","Menon","Gupta","Chopra","Verma","Singh","Joshi"
    };
    private static final String[] CITIES = {
        "New York","Los Angeles","Chicago","Houston","Phoenix","Philadelphia",
        "San Antonio","San Diego","Dallas","San Jose","Austin","Jacksonville",
        "Boston","Columbus","Charlotte","Fort Worth","Memphis","Baltimore",
        "Nashville","Seattle","Hyderabad","Bangalore","Chennai","Mumbai","Pune"
    };
    private static final String[] STATES = {
        "NY","CA","IL","TX","AZ","PA","TX","CA","TX","CA","TX","FL",
        "MA","OH","NC","TX","TN","MD","TN","WA","TG","KA","TN","MH","MH"
    };
    private static final String[] RACES = {
        "White","Black or African American","Asian","Hispanic or Latino","Other"
    };
    private static final String[] GENDERS = {"M","F"};

    // ── Condition profiles ────────────────────────────────────────────────────────
    private record ConditionProfile(
        String description, String snomedCode, String rxnormCode, String medDesc,
        String procSnomedCode, String procDesc
    ) {}

    private static final List<ConditionProfile> CONDITION_PROFILES = List.of(
        new ConditionProfile("Essential Hypertension","59621000",
            "29046","Lisinopril 10mg daily","10184006","Annual Blood Pressure Check"),
        new ConditionProfile("Type 2 Diabetes Mellitus","44054006",
            "860975","Metformin 500mg twice daily","104091002","Foot Examination"),
        new ConditionProfile("Asthma","195967001",
            "2108226","Albuterol Inhaler 90mcg","56183000","Pulmonary Function Test"),
        new ConditionProfile("Hyperlipidemia","55822004",
            "476345","Atorvastatin 20mg daily","33746003","Lipid Panel"),
        new ConditionProfile("Hypothyroidism","40930008",
            "10582","Levothyroxine 50mcg daily","61167004","Thyroid Function Test"),
        new ConditionProfile("Generalized Anxiety Disorder","21897009",
            "36437","Sertraline 50mg daily","182813001","Psychological Assessment"),
        new ConditionProfile("Major Depressive Disorder","370143000",
            "596926","Escitalopram 10mg daily","182813001","Depression Screening"),
        new ConditionProfile("Osteoarthritis of Knee","57676002",
            "142442","Naproxen 500mg twice daily","168537006","X-Ray Knee"),
        new ConditionProfile("Chronic Obstructive Pulmonary Disease","13645005",
            "896188","Tiotropium Inhaler 18mcg daily","127783003","Spirometry"),
        new ConditionProfile("Coronary Artery Disease","53741008",
            "212033","Aspirin 81mg daily","29303009","Electrocardiogram"),
        new ConditionProfile("Atrial Fibrillation","49436004",
            "114282","Warfarin 5mg daily","40701008","Echocardiogram"),
        new ConditionProfile("Chronic Kidney Disease Stage 3","433144002",
            "29046","Amlodipine 5mg daily","70288006","Kidney Function Panel"),
        new ConditionProfile("Gastroesophageal Reflux Disease","235595009",
            "7646","Omeprazole 20mg daily","386019008","Upper GI Endoscopy"),
        new ConditionProfile("Obesity","414916001",
            "614391","Orlistat 120mg with meals","171231001","Body Mass Index Measurement"),
        new ConditionProfile("Rheumatoid Arthritis","69896004",
            "1009301","Methotrexate 15mg weekly","168537006","Joint X-Ray"),
        new ConditionProfile("COVID-19","840539006",
            "2552701","Paxlovid Nirmatrelvir/Ritonavir","1240491000000103","COVID-19 PCR Test"),
        new ConditionProfile("Urinary Tract Infection","68566005",
            "476574","Nitrofurantoin 100mg twice daily","313391003","Urinalysis"),
        new ConditionProfile("Migraine","37796009",
            "1649649","Sumatriptan 50mg as needed","716020006","Neurological Examination"),
        new ConditionProfile("Iron Deficiency Anemia","87522002",
            "310468","Ferrous Sulfate 325mg daily","26604007","Complete Blood Count"),
        new ConditionProfile("Prediabetes","15777000",
            "860975","Metformin 500mg daily","102812006","Glucose Tolerance Test")
    );

    private static final String[] ALLERGY_NAMES = {
        "Penicillin","Sulfa drugs","Aspirin","Ibuprofen","Shellfish","Peanuts",
        "Latex","Codeine","Amoxicillin","Bee stings","Cat dander","Tree pollen",
        "Erythromycin","Tetracycline","Morphine"
    };
    private static final String[] ALLERGY_REACTIONS = {
        "Rash","Hives","Anaphylaxis","Swelling","Shortness of breath",
        "Itching","Nausea","Vomiting","Dizziness"
    };
    private static final String[] SEVERITIES = {"LOW","MODERATE","HIGH"};

    // ── Observations per condition ────────────────────────────────────────────────
    private record ObsTemplate(String desc, String loincCode, String unit, double min, double max) {}

    private static final Map<String, List<ObsTemplate>> CONDITION_OBS = new HashMap<>();
    static {
        CONDITION_OBS.put("Essential Hypertension", List.of(
            new ObsTemplate("Systolic Blood Pressure","8480-6","mmHg",130,180),
            new ObsTemplate("Diastolic Blood Pressure","8462-4","mmHg",80,110),
            new ObsTemplate("Heart Rate","8867-4","bpm",65,90)
        ));
        CONDITION_OBS.put("Type 2 Diabetes Mellitus", List.of(
            new ObsTemplate("Blood Glucose","2345-7","mg/dL",110,280),
            new ObsTemplate("Hemoglobin A1c","4548-4","%",6.5,11.0),
            new ObsTemplate("Fasting Blood Sugar","14771-0","mg/dL",100,250)
        ));
        CONDITION_OBS.put("Hyperlipidemia", List.of(
            new ObsTemplate("LDL Cholesterol","2089-1","mg/dL",130,220),
            new ObsTemplate("HDL Cholesterol","2085-9","mg/dL",25,55),
            new ObsTemplate("Total Cholesterol","2093-3","mg/dL",200,280)
        ));
        CONDITION_OBS.put("Asthma", List.of(
            new ObsTemplate("Peak Expiratory Flow","19935-6","L/min",200,450),
            new ObsTemplate("Oxygen Saturation","59408-5","%",90,98)
        ));
        CONDITION_OBS.put("Hypothyroidism", List.of(
            new ObsTemplate("TSH Thyroid Stimulating Hormone","3016-3","mIU/L",4.5,12.0),
            new ObsTemplate("Free T4","3024-7","ng/dL",0.5,0.9)
        ));
        CONDITION_OBS.put("Chronic Kidney Disease Stage 3", List.of(
            new ObsTemplate("Serum Creatinine","38483-4","mg/dL",1.4,3.0),
            new ObsTemplate("eGFR","33914-3","mL/min/1.73m2",30,59),
            new ObsTemplate("Blood Urea Nitrogen","3094-0","mg/dL",20,50)
        ));
        CONDITION_OBS.put("Obesity", List.of(
            new ObsTemplate("Body Mass Index","39156-5","kg/m2",30,45),
            new ObsTemplate("Body Weight","29463-7","kg",85,150)
        ));
        CONDITION_OBS.put("Iron Deficiency Anemia", List.of(
            new ObsTemplate("Hemoglobin","718-7","g/dL",7.0,11.5),
            new ObsTemplate("Serum Ferritin","2276-4","ng/mL",3,20),
            new ObsTemplate("Hematocrit","4544-3","%",25,36)
        ));
        CONDITION_OBS.put("COVID-19", List.of(
            new ObsTemplate("Oxygen Saturation","59408-5","%",88,97),
            new ObsTemplate("Body Temperature","8310-5","degF",99.5,104.0),
            new ObsTemplate("Respiratory Rate","9279-1","breaths/min",18,30)
        ));
        CONDITION_OBS.put("Prediabetes", List.of(
            new ObsTemplate("Blood Glucose","2345-7","mg/dL",100,125),
            new ObsTemplate("Hemoglobin A1c","4548-4","%",5.7,6.4)
        ));
        CONDITION_OBS.put("Coronary Artery Disease", List.of(
            new ObsTemplate("Heart Rate","8867-4","bpm",60,100),
            new ObsTemplate("Systolic Blood Pressure","8480-6","mmHg",110,160)
        ));
        CONDITION_OBS.put("Atrial Fibrillation", List.of(
            new ObsTemplate("Heart Rate","8867-4","bpm",80,150),
            new ObsTemplate("INR","6301-6","ratio",1.5,3.5)
        ));
    }

    private static final List<ObsTemplate> DEFAULT_OBS = List.of(
        new ObsTemplate("Body Height","8302-2","cm",150,195),
        new ObsTemplate("Body Weight","29463-7","kg",50,120),
        new ObsTemplate("Heart Rate","8867-4","bpm",60,100)
    );

    @Override
    @Transactional
    public void run(String... args) {
        long existing = patientRepository.count();
        if (existing >= 50) {
            log.info("LargeDemoDataGenerator: {} patients already exist, skipping generation.", existing);
            return;
        }

        log.info("LargeDemoDataGenerator: Generating 250 synthetic patients (current count={})…", existing);
        int generated = 0;

        for (int i = 1; i <= 250; i++) {
            try {
                Patient patient = generatePatient(i);
                patientRepository.save(patient);

                // Assign 1–3 conditions
                int numConditions = 1 + rng.nextInt(3);
                List<ConditionProfile> chosen = pickRandom(CONDITION_PROFILES, numConditions);

                for (ConditionProfile profile : chosen) {
                    LocalDate condStart = randomDate(1990, 2023);

                    Condition condition = Condition.builder()
                        .patient(patient)
                        .snomedCode(profile.snomedCode())
                        .conditionDescription(profile.description())
                        .status("active")
                        .startDate(condStart)
                        .build();
                    conditionRepository.save(condition);

                    Medication med = Medication.builder()
                        .patient(patient)
                        .rxnormCode(profile.rxnormCode())
                        .medicationDescription(profile.medDesc())
                        .status("active")
                        .startDate(condStart.plusDays(rng.nextInt(30)))
                        .reasonDescription(profile.description())
                        .build();
                    medicationRepository.save(med);

                    // Condition-specific observations
                    List<ObsTemplate> obsList = CONDITION_OBS.getOrDefault(profile.description(), List.of());
                    for (ObsTemplate obs : obsList) {
                        double val = obs.min() + rng.nextDouble() * (obs.max() - obs.min());
                        observationRepository.save(Observation.builder()
                            .patient(patient)
                            .loincCode(obs.loincCode())
                            .observationDescription(obs.desc())
                            .observationValue(String.format("%.1f", val))
                            .observationValueNumeric(val)
                            .unit(obs.unit())
                            .observationDate(condStart.plusDays(rng.nextInt(60)).atStartOfDay())
                            .build());
                    }

                    // Procedure
                    procedureRepository.save(Procedure.builder()
                        .patient(patient)
                        .snomedCode(profile.procSnomedCode())
                        .procedureDescription(profile.procDesc())
                        .procedureDate(condStart.plusDays(7 + rng.nextInt(30)))
                        .reasonDescription(profile.description())
                        .build());
                }

                // Default observations (height, weight, heart rate)
                for (ObsTemplate obs : DEFAULT_OBS) {
                    double val = obs.min() + rng.nextDouble() * (obs.max() - obs.min());
                    observationRepository.save(Observation.builder()
                        .patient(patient)
                        .loincCode(obs.loincCode())
                        .observationDescription(obs.desc())
                        .observationValue(String.format("%.1f", val))
                        .observationValueNumeric(val)
                        .unit(obs.unit())
                        .observationDate(randomDate(2020, 2024).atStartOfDay())
                        .build());
                }

                // 60% chance of allergy
                if (rng.nextDouble() < 0.60) {
                    String allergyName = ALLERGY_NAMES[rng.nextInt(ALLERGY_NAMES.length)];
                    allergyRepository.save(Allergy.builder()
                        .patient(patient)
                        .snomedCode("ALLG-" + allergyName.substring(0, Math.min(5, allergyName.length())).toUpperCase())
                        .allergyDescription(allergyName)
                        .allergyType("allergy")
                        .reactionDescription(ALLERGY_REACTIONS[rng.nextInt(ALLERGY_REACTIONS.length)])
                        .severity(SEVERITIES[rng.nextInt(SEVERITIES.length)])
                        .status("active")
                        .startDate(randomDate(2000, 2023))
                        .build());
                }

                // 1–2 encounters
                int numEncounters = 1 + rng.nextInt(2);
                for (int e = 0; e < numEncounters; e++) {
                    LocalDate encDate = randomDate(2020, 2024);
                    encounterRepository.save(Encounter.builder()
                        .patient(patient)
                        .syntheaId("ENC-SYNTH-" + i + "-" + e)
                        .encounterCode("AMB-" + i + "-" + e)
                        .encounterClass(rng.nextBoolean() ? "outpatient" : "ambulatory")
                        .encounterDescription(rng.nextBoolean() ? "Annual Wellness Visit" : "Follow-up Visit")
                        .startDate(encDate.atStartOfDay())
                        .stopDate(encDate.atTime(1, 0))
                        .reasonDescription(!chosen.isEmpty() ? chosen.get(0).description() : "Routine checkup")
                        .build());
                }

                // Build evidence chunks for this patient
                evidenceService.buildAndStoreEvidenceChunks(patient.getId());

                generated++;
                if (generated % 50 == 0) {
                    log.info("LargeDemoDataGenerator: Generated {}/250 patients…", generated);
                }
            } catch (Exception ex) {
                log.warn("Failed to generate patient #{}: {}", i, ex.getMessage());
            }
        }

        log.info("LargeDemoDataGenerator: Completed. Generated {} synthetic patients. Total in DB: {}",
            generated, patientRepository.count());
    }

    private Patient generatePatient(int index) {
        String gender = GENDERS[rng.nextInt(GENDERS.length)];
        String firstName = "M".equals(gender)
            ? FIRST_MALE[rng.nextInt(FIRST_MALE.length)]
            : FIRST_FEMALE[rng.nextInt(FIRST_FEMALE.length)];
        String lastName = LAST_NAMES[rng.nextInt(LAST_NAMES.length)];
        int cityIdx = rng.nextInt(CITIES.length);
        int birthYear = 1935 + rng.nextInt(70);
        int birthMonth = 1 + rng.nextInt(12);
        int birthDay = 1 + rng.nextInt(28);

        return Patient.builder()
            .syntheaId("SYNTH-" + String.format("%04d", index))
            .firstName(firstName)
            .lastName(lastName)
            .birthDate(LocalDate.of(birthYear, birthMonth, birthDay))
            .gender(gender)
            .race(RACES[rng.nextInt(RACES.length)])
            .city(CITIES[cityIdx])
            .state(cityIdx < STATES.length ? STATES[cityIdx] : "US")
            .build();
    }

    private LocalDate randomDate(int fromYear, int toYear) {
        int year = fromYear + rng.nextInt(toYear - fromYear + 1);
        int month = 1 + rng.nextInt(12);
        int day = 1 + rng.nextInt(28);
        return LocalDate.of(year, month, day);
    }

    private <T> List<T> pickRandom(List<T> list, int count) {
        List<T> copy = new ArrayList<>(list);
        Collections.shuffle(copy, rng);
        return copy.subList(0, Math.min(count, copy.size()));
    }
}
