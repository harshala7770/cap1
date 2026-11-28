package com.clinicqa.timeline;

import com.clinicqa.dto.TimelineEventDTO;
import com.clinicqa.repository.*;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TimelineService {

    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final ProcedureRepository procedureRepository;
    private final MedicalDocumentRepository medicalDocumentRepository;
    private final PatientService patientService;

    /**
     * Builds a unified, date-sorted timeline for a patient across all clinical record types.
     *
     * @param patientId the patient ID
     * @param from      optional start date filter (inclusive)
     * @param to        optional end date filter (inclusive)
     * @return sorted list of timeline events, most recent first
     */
    public List<TimelineEventDTO> getPatientTimeline(Long patientId, LocalDate from, LocalDate to) {
        patientService.validatePatientExists(patientId);
        List<TimelineEventDTO> events = new ArrayList<>();

        // --- Encounters ---
        encounterRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(e -> {
            if (e.getStartDate() != null) {
                LocalDate eventDate = e.getStartDate().toLocalDate();
                if (isInRange(eventDate, from, to)) {
                    events.add(TimelineEventDTO.builder()
                        .id(e.getId())
                        .eventDate(eventDate)
                        .eventType("ENCOUNTER")
                        .title(e.getEncounterClass() != null ? e.getEncounterClass().toUpperCase() + " Visit" : "Visit")
                        .description(e.getEncounterDescription())
                        .subType(e.getEncounterClass())
                        .status("completed")
                        .sourceId(e.getId())
                        .value(e.getOrganization())
                        .build());
                }
            }
        });

        // --- Conditions ---
        conditionRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(c -> {
            if (c.getStartDate() != null && isInRange(c.getStartDate(), from, to)) {
                events.add(TimelineEventDTO.builder()
                    .id(c.getId())
                    .eventDate(c.getStartDate())
                    .eventType("CONDITION")
                    .title("Diagnosis: " + c.getConditionDescription())
                    .description(c.getConditionDescription())
                    .status(c.getStatus())
                    .sourceId(c.getId())
                    .build());
            }
        });

        // --- Medications ---
        medicationRepository.findByPatientIdOrderByStartDateDesc(patientId).forEach(m -> {
            if (m.getStartDate() != null && isInRange(m.getStartDate(), from, to)) {
                events.add(TimelineEventDTO.builder()
                    .id(m.getId())
                    .eventDate(m.getStartDate())
                    .eventType("MEDICATION")
                    .title("Medication: " + m.getMedicationDescription())
                    .description(m.getMedicationDescription() +
                        (m.getReasonDescription() != null ? " for " + m.getReasonDescription() : ""))
                    .status(m.getStatus())
                    .sourceId(m.getId())
                    .build());
            }
        });

        // --- Procedures ---
        procedureRepository.findByPatientIdOrderByProcedureDateDesc(patientId).forEach(p -> {
            if (p.getProcedureDate() != null && isInRange(p.getProcedureDate(), from, to)) {
                events.add(TimelineEventDTO.builder()
                    .id(p.getId())
                    .eventDate(p.getProcedureDate())
                    .eventType("PROCEDURE")
                    .title("Procedure: " + p.getProcedureDescription())
                    .description(p.getProcedureDescription())
                    .sourceId(p.getId())
                    .build());
            }
        });

        // --- Documents ---
        medicalDocumentRepository.findByPatientIdOrderByUploadDateDesc(patientId).forEach(d -> {
            if (d.getDocumentDate() != null && isInRange(d.getDocumentDate(), from, to)) {
                events.add(TimelineEventDTO.builder()
                    .id(d.getId())
                    .eventDate(d.getDocumentDate())
                    .eventType("DOCUMENT")
                    .title("Document: " + d.getOriginalFilename())
                    .description(d.getDocumentType())
                    .status(d.getStatus() != null ? d.getStatus().name() : null)
                    .sourceId(d.getId())
                    .build());
            }
        });

        events.sort(Comparator.comparing(TimelineEventDTO::getEventDate).reversed());
        return events;
    }

    /**
     * Checks whether a date falls within an optional [from, to] range.
     */
    private boolean isInRange(LocalDate date, LocalDate from, LocalDate to) {
        if (date == null) return false;
        if (from != null && date.isBefore(from)) return false;
        if (to != null && date.isAfter(to)) return false;
        return true;
    }
}
