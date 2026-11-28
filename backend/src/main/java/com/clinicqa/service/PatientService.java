package com.clinicqa.service;

import com.clinicqa.dto.*;
import com.clinicqa.entity.*;
import com.clinicqa.exception.ResourceNotFoundException;
import com.clinicqa.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PatientService {

    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final ObservationRepository observationRepository;
    private final ProcedureRepository procedureRepository;
    private final AllergyRepository allergyRepository;
    private final MedicalDocumentRepository medicalDocumentRepository;

    public Page<PatientDTO> getAllPatients(Pageable pageable) {
        return patientRepository.findAllOrderedByName(pageable).map(this::toPatientDTO);
    }

    public Page<PatientDTO> searchPatients(String search, Pageable pageable) {
        return patientRepository.searchPatients(search, pageable).map(this::toPatientDTO);
    }

    public PatientDTO getPatientById(Long id) {
        Patient patient = findPatientOrThrow(id);
        return toPatientDTO(patient);
    }

    public PatientOverviewDTO getPatientOverview(Long id) {
        Patient patient = findPatientOrThrow(id);
        return PatientOverviewDTO.builder()
            .patient(toPatientDTO(patient))
            .encounterCount(encounterRepository.countByPatientId(id))
            .conditionCount(conditionRepository.countByPatientId(id))
            .medicationCount(medicationRepository.countByPatientId(id))
            .observationCount(observationRepository.countByPatientId(id))
            .procedureCount(procedureRepository.countByPatientId(id))
            .allergyCount(allergyRepository.countByPatientId(id))
            .documentCount(medicalDocumentRepository.findByPatientIdOrderByUploadDateDesc(id).size())
            .activeConditions(conditionRepository.findActiveByPatientId(id).stream()
                .map(this::toConditionDTO).limit(10).collect(Collectors.toList()))
            .activeMedications(medicationRepository.findActiveByPatientId(id).stream()
                .map(this::toMedicationDTO).limit(10).collect(Collectors.toList()))
            .allergies(allergyRepository.findByPatientIdOrderByStartDateDesc(id).stream()
                .map(this::toAllergyDTO).collect(Collectors.toList()))
            .build();
    }

    public Page<EncounterDTO> getPatientEncounters(Long patientId, Pageable pageable) {
        validatePatientExists(patientId);
        return encounterRepository.findByPatientIdOrderByStartDateDesc(patientId, pageable)
            .map(this::toEncounterDTO);
    }

    public Page<ConditionDTO> getPatientConditions(Long patientId, Pageable pageable) {
        validatePatientExists(patientId);
        return conditionRepository.findByPatientIdOrderByStartDateDesc(patientId, pageable)
            .map(this::toConditionDTO);
    }

    public Page<MedicationDTO> getPatientMedications(Long patientId, Pageable pageable) {
        validatePatientExists(patientId);
        return medicationRepository.findByPatientIdOrderByStartDateDesc(patientId, pageable)
            .map(this::toMedicationDTO);
    }

    public Page<ObservationDTO> getPatientObservations(Long patientId, Pageable pageable) {
        validatePatientExists(patientId);
        return observationRepository.findByPatientIdOrderByObservationDateDesc(patientId, pageable)
            .map(this::toObservationDTO);
    }

    public Page<ProcedureDTO> getPatientProcedures(Long patientId, Pageable pageable) {
        validatePatientExists(patientId);
        return procedureRepository.findByPatientIdOrderByProcedureDateDesc(patientId, pageable)
            .map(this::toProcedureDTO);
    }

    public List<AllergyDTO> getPatientAllergies(Long patientId) {
        validatePatientExists(patientId);
        return allergyRepository.findByPatientIdOrderByStartDateDesc(patientId).stream()
            .map(this::toAllergyDTO)
            .collect(Collectors.toList());
    }

    public List<String> getDistinctObservationTypes(Long patientId) {
        validatePatientExists(patientId);
        return observationRepository.findDistinctDescriptionsByPatientId(patientId);
    }

    public Patient findPatientOrThrow(Long id) {
        return patientRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Patient", id));
    }

    public void validatePatientExists(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Patient", id);
        }
    }

    // ---- Mappers ----

    public PatientDTO toPatientDTO(Patient p) {
        return PatientDTO.builder()
            .id(p.getId()).syntheaId(p.getSyntheaId())
            .firstName(p.getFirstName()).lastName(p.getLastName())
            .fullName(p.getFullName()).birthDate(p.getBirthDate())
            .gender(p.getGender()).race(p.getRace()).ethnicity(p.getEthnicity())
            .address(p.getAddress()).city(p.getCity()).state(p.getState()).zip(p.getZip())
            .maritalStatus(p.getMaritalStatus())
            .income(p.getIncome())
            .healthcareExpenses(p.getHealthcareExpenses())
            .healthcareCoverage(p.getHealthcareCoverage())
            .build();
    }

    public EncounterDTO toEncounterDTO(Encounter e) {
        return EncounterDTO.builder()
            .id(e.getId()).patientId(e.getPatient().getId())
            .encounterClass(e.getEncounterClass())
            .encounterCode(e.getEncounterCode())
            .encounterDescription(e.getEncounterDescription())
            .startDate(e.getStartDate()).stopDate(e.getStopDate())
            .organization(e.getOrganization()).provider(e.getProvider())
            .reasonDescription(e.getReasonDescription())
            .totalClaimCost(e.getTotalClaimCost())
            .build();
    }

    public ConditionDTO toConditionDTO(Condition c) {
        return ConditionDTO.builder()
            .id(c.getId()).patientId(c.getPatient().getId())
            .snomedCode(c.getSnomedCode())
            .conditionDescription(c.getConditionDescription())
            .startDate(c.getStartDate()).stopDate(c.getStopDate())
            .status(c.getStatus()).build();
    }

    public MedicationDTO toMedicationDTO(Medication m) {
        return MedicationDTO.builder()
            .id(m.getId()).patientId(m.getPatient().getId())
            .rxnormCode(m.getRxnormCode())
            .medicationDescription(m.getMedicationDescription())
            .startDate(m.getStartDate()).stopDate(m.getStopDate())
            .status(m.getStatus())
            .reasonDescription(m.getReasonDescription())
            .totalCost(m.getTotalCost())
            .build();
    }

    public ObservationDTO toObservationDTO(Observation o) {
        return ObservationDTO.builder()
            .id(o.getId()).patientId(o.getPatient().getId())
            .loincCode(o.getLoincCode())
            .observationDescription(o.getObservationDescription())
            .observationValue(o.getObservationValue())
            .observationValueNumeric(o.getObservationValueNumeric())
            .unit(o.getUnit())
            .observationType(o.getObservationType())
            .observationDate(o.getObservationDate())
            .isAbnormal(o.getIsAbnormal())
            .referenceRangeLow(o.getReferenceRangeLow())
            .referenceRangeHigh(o.getReferenceRangeHigh())
            .build();
    }

    public ProcedureDTO toProcedureDTO(Procedure p) {
        return ProcedureDTO.builder()
            .id(p.getId()).patientId(p.getPatient().getId())
            .snomedCode(p.getSnomedCode())
            .procedureDescription(p.getProcedureDescription())
            .procedureDate(p.getProcedureDate())
            .baseCost(p.getBaseCost())
            .reasonDescription(p.getReasonDescription())
            .build();
    }

    public AllergyDTO toAllergyDTO(Allergy a) {
        return AllergyDTO.builder()
            .id(a.getId()).patientId(a.getPatient().getId())
            .allergyDescription(a.getAllergyDescription())
            .allergyType(a.getAllergyType())
            .category(a.getCategory())
            .reactionDescription(a.getReactionDescription())
            .severity(a.getSeverity())
            .startDate(a.getStartDate())
            .status(a.getStatus())
            .build();
    }
}
