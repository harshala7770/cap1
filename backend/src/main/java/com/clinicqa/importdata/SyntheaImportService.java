package com.clinicqa.importdata;

import com.clinicqa.dto.ImportJobDTO;
import com.clinicqa.entity.*;
import com.clinicqa.repository.*;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SyntheaImportService {

    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final ProcedureRepository procedureRepository;
    private final AllergyRepository allergyRepository;
    private final ImportJobRepository importJobRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'");
    private static final DateTimeFormatter DATE_ONLY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Async
    @Transactional
    public void importFromDirectory(String csvDirectory, Long jobId) {
        ImportJob job = importJobRepository.findById(jobId).orElseThrow();
        job.setStatus(ImportJob.ImportStatus.RUNNING);
        job.setStartTime(LocalDateTime.now());
        importJobRepository.save(job);

        int totalImported = 0, totalSkipped = 0, totalFailed = 0;
        List<String> errors = new ArrayList<>();

        Path dir = Paths.get(csvDirectory);

        try {
            // Import in dependency order
            if (Files.exists(dir.resolve("patients.csv"))) {
                int[] result = importPatients(dir.resolve("patients.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("encounters.csv"))) {
                int[] result = importEncounters(dir.resolve("encounters.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("conditions.csv"))) {
                int[] result = importConditions(dir.resolve("conditions.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("medications.csv"))) {
                int[] result = importMedications(dir.resolve("medications.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("observations.csv"))) {
                int[] result = importObservations(dir.resolve("observations.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("procedures.csv"))) {
                int[] result = importProcedures(dir.resolve("procedures.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }
            if (Files.exists(dir.resolve("allergies.csv"))) {
                int[] result = importAllergies(dir.resolve("allergies.csv").toString());
                totalImported += result[0]; totalSkipped += result[1]; totalFailed += result[2];
            }

            job.setStatus(ImportJob.ImportStatus.COMPLETED);
        } catch (Exception ex) {
            log.error("Import failed: {}", ex.getMessage(), ex);
            job.setStatus(ImportJob.ImportStatus.FAILED);
            job.setErrorMessage(ex.getMessage());
        }

        job.setImportedRows(totalImported);
        job.setSkippedRows(totalSkipped);
        job.setFailedRows(totalFailed);
        job.setTotalRows(totalImported + totalSkipped + totalFailed);
        job.setEndTime(LocalDateTime.now());
        importJobRepository.save(job);
        log.info("Import done: imported={}, skipped={}, failed={}", totalImported, totalSkipped, totalFailed);
    }

    private int[] importPatients(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String syntheaId = get(row, headers, "id");
                    if (syntheaId == null || syntheaId.isBlank()) { failed++; continue; }
                    if (patientRepository.existsBySyntheaId(syntheaId)) { skipped++; continue; }

                    Patient p = Patient.builder()
                        .syntheaId(syntheaId)
                        .firstName(get(row, headers, "first"))
                        .lastName(get(row, headers, "last"))
                        .birthDate(parseDate(get(row, headers, "birthdate")))
                        .gender(get(row, headers, "gender"))
                        .race(get(row, headers, "race"))
                        .ethnicity(get(row, headers, "ethnicity"))
                        .address(get(row, headers, "address"))
                        .city(get(row, headers, "city"))
                        .state(get(row, headers, "state"))
                        .zip(get(row, headers, "zip"))
                        .county(get(row, headers, "county"))
                        .birthPlace(get(row, headers, "birthplace"))
                        .maritalStatus(get(row, headers, "marital"))
                        .ssn(get(row, headers, "ssn"))
                        .income(parseBigDecimal(get(row, headers, "income")))
                        .healthcareExpenses(parseBigDecimal(get(row, headers, "healthcare_expenses")))
                        .healthcareCoverage(parseBigDecimal(get(row, headers, "healthcare_coverage")))
                        .build();
                    patientRepository.save(p);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Failed to import patient row: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Patients: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importEncounters(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String syntheaId = get(row, headers, "id");
                    String patientSyntheaId = get(row, headers, "patient");
                    if (syntheaId == null || patientSyntheaId == null) { failed++; continue; }
                    if (encounterRepository.existsBySyntheaId(syntheaId)) { skipped++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    Encounter e = Encounter.builder()
                        .syntheaId(syntheaId)
                        .patient(patient.get())
                        .encounterClass(get(row, headers, "encounterclass"))
                        .encounterCode(get(row, headers, "code"))
                        .encounterDescription(get(row, headers, "description"))
                        .startDate(parseDateTime(get(row, headers, "start")))
                        .stopDate(parseDateTime(get(row, headers, "stop")))
                        .organization(get(row, headers, "organization"))
                        .provider(get(row, headers, "provider"))
                        .payer(get(row, headers, "payer"))
                        .baseEncounterCost(parseBigDecimal(get(row, headers, "base_encounter_cost")))
                        .totalClaimCost(parseBigDecimal(get(row, headers, "total_claim_cost")))
                        .payerCoverage(parseBigDecimal(get(row, headers, "payer_coverage")))
                        .reasonCode(get(row, headers, "reasoncode"))
                        .reasonDescription(get(row, headers, "reasondescription"))
                        .build();
                    encounterRepository.save(e);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Encounter row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Encounters: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importConditions(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String patientSyntheaId = get(row, headers, "patient");
                    String code = get(row, headers, "code");
                    String startStr = get(row, headers, "start");
                    if (patientSyntheaId == null || code == null) { failed++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    LocalDate startDate = parseDate(startStr);
                    if (conditionRepository.existsByPatientIdAndSnomedCodeAndStartDate(
                            patient.get().getId(), code, startDate)) { skipped++; continue; }

                    Condition c = Condition.builder()
                        .patient(patient.get())
                        .snomedCode(code)
                        .conditionDescription(get(row, headers, "description"))
                        .startDate(startDate)
                        .stopDate(parseDate(get(row, headers, "stop")))
                        .status(get(row, headers, "stop") != null && !get(row, headers, "stop").isBlank() ? "resolved" : "active")
                        .build();
                    conditionRepository.save(c);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Condition row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Conditions: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importMedications(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String patientSyntheaId = get(row, headers, "patient");
                    String code = get(row, headers, "code");
                    if (patientSyntheaId == null || code == null) { failed++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    LocalDate startDate = parseDate(get(row, headers, "start"));
                    if (medicationRepository.existsByPatientIdAndRxnormCodeAndStartDate(
                            patient.get().getId(), code, startDate)) { skipped++; continue; }

                    String stopStr = get(row, headers, "stop");
                    Medication m = Medication.builder()
                        .patient(patient.get())
                        .rxnormCode(code)
                        .medicationDescription(get(row, headers, "description"))
                        .startDate(startDate)
                        .stopDate(parseDate(stopStr))
                        .status(stopStr == null || stopStr.isBlank() ? "active" : "stopped")
                        .baseCost(parseBigDecimal(get(row, headers, "base_cost")))
                        .payerCoverage(parseBigDecimal(get(row, headers, "payer_coverage")))
                        .totalCost(parseBigDecimal(get(row, headers, "totalcost")))
                        .reasonCode(get(row, headers, "reasoncode"))
                        .reasonDescription(get(row, headers, "reasondescription"))
                        .build();
                    medicationRepository.save(m);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Medication row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Medications: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importObservations(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String patientSyntheaId = get(row, headers, "patient");
                    if (patientSyntheaId == null) { failed++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    String valueStr = get(row, headers, "value");
                    Double numericValue = null;
                    try {
                        if (valueStr != null && !valueStr.isBlank()) numericValue = Double.parseDouble(valueStr);
                    } catch (NumberFormatException ignored) {}

                    Observation o = Observation.builder()
                        .patient(patient.get())
                        .loincCode(get(row, headers, "code"))
                        .observationDescription(get(row, headers, "description"))
                        .observationValue(valueStr)
                        .observationValueNumeric(numericValue)
                        .unit(get(row, headers, "units"))
                        .observationType(get(row, headers, "type"))
                        .observationDate(parseDateTime(get(row, headers, "date")))
                        .build();
                    observationRepository.save(o);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Observation row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Observations: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importProcedures(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String patientSyntheaId = get(row, headers, "patient");
                    if (patientSyntheaId == null) { failed++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    Procedure p = Procedure.builder()
                        .patient(patient.get())
                        .snomedCode(get(row, headers, "code"))
                        .procedureDescription(get(row, headers, "description"))
                        .procedureDate(parseDate(get(row, headers, "start") != null ? get(row, headers, "start") : get(row, headers, "date")))
                        .baseCost(parseBigDecimal(get(row, headers, "base_cost")))
                        .reasonCode(get(row, headers, "reasoncode"))
                        .reasonDescription(get(row, headers, "reasondescription"))
                        .build();
                    procedureRepository.save(p);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Procedure row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Procedures: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    private int[] importAllergies(String csvPath) throws IOException, CsvException {
        int imported = 0, skipped = 0, failed = 0;
        Map<String, Integer> headers = new HashMap<>();
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvPath)).build()) {
            String[] headerRow = reader.readNext();
            for (int i = 0; i < headerRow.length; i++) headers.put(headerRow[i].toLowerCase().trim(), i);

            String[] row;
            while ((row = reader.readNext()) != null) {
                try {
                    String patientSyntheaId = get(row, headers, "patient");
                    String code = get(row, headers, "code");
                    if (patientSyntheaId == null) { failed++; continue; }

                    Optional<Patient> patient = patientRepository.findBySyntheaId(patientSyntheaId);
                    if (patient.isEmpty()) { skipped++; continue; }

                    LocalDate startDate = parseDate(get(row, headers, "start"));
                    if (code != null && allergyRepository.existsByPatientIdAndSnomedCodeAndStartDate(
                            patient.get().getId(), code, startDate)) { skipped++; continue; }

                    Allergy a = Allergy.builder()
                        .patient(patient.get())
                        .snomedCode(code)
                        .allergyDescription(get(row, headers, "description"))
                        .allergyType(get(row, headers, "type"))
                        .category(get(row, headers, "category"))
                        .reactionCode(get(row, headers, "reaction1"))
                        .reactionDescription(get(row, headers, "description1"))
                        .severity(get(row, headers, "severity1"))
                        .startDate(startDate)
                        .stopDate(parseDate(get(row, headers, "stop")))
                        .status(get(row, headers, "stop") != null && !get(row, headers, "stop").isBlank() ? "resolved" : "active")
                        .build();
                    allergyRepository.save(a);
                    imported++;
                } catch (Exception ex) {
                    log.warn("Allergy row failed: {}", ex.getMessage());
                    failed++;
                }
            }
        }
        log.info("Allergies: imported={}, skipped={}, failed={}", imported, skipped, failed);
        return new int[]{imported, skipped, failed};
    }

    public ImportJob createJob(String jobName) {
        ImportJob job = ImportJob.builder().jobName(jobName).status(ImportJob.ImportStatus.PENDING).build();
        return importJobRepository.save(job);
    }

    public List<ImportJobDTO> getAllJobs() {
        return importJobRepository.findAllByOrderByCreatedAtDesc().stream()
            .map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<ImportJobDTO> getJobById(Long id) {
        return importJobRepository.findById(id).map(this::toDTO);
    }

    // Helpers
    private String get(String[] row, Map<String, Integer> headers, String col) {
        Integer idx = headers.get(col.toLowerCase());
        if (idx == null || idx >= row.length) return null;
        String val = row[idx].trim();
        return val.isEmpty() ? null : val;
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s.substring(0, 10), DATE_ONLY_FMT); } catch (Exception ex) { return null; }
    }

    private LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            if (s.length() >= 10) {
                return LocalDate.parse(s.substring(0, 10), DATE_ONLY_FMT).atStartOfDay();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s); } catch (Exception ex) { return null; }
    }

    private ImportJobDTO toDTO(ImportJob j) {
        return ImportJobDTO.builder()
            .id(j.getId()).jobName(j.getJobName()).status(j.getStatus() != null ? j.getStatus().name() : null)
            .startTime(j.getStartTime()).endTime(j.getEndTime())
            .totalRows(j.getTotalRows()).importedRows(j.getImportedRows())
            .skippedRows(j.getSkippedRows()).failedRows(j.getFailedRows())
            .errorMessage(j.getErrorMessage()).createdAt(j.getCreatedAt())
            .build();
    }
}
