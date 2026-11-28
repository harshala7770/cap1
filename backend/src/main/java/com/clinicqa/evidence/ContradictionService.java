package com.clinicqa.evidence;

import com.clinicqa.dto.ContradictionDTO;
import com.clinicqa.entity.Contradiction;
import com.clinicqa.entity.Medication;
import com.clinicqa.entity.Allergy;
import com.clinicqa.repository.ContradictionRepository;
import com.clinicqa.repository.MedicationRepository;
import com.clinicqa.repository.AllergyRepository;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContradictionService {

    private final ContradictionRepository contradictionRepository;
    private final MedicationRepository medicationRepository;
    private final AllergyRepository allergyRepository;
    private final PatientService patientService;

    /**
     * Retrieves all previously detected contradictions for the given patient.
     */
    @Transactional(readOnly = true)
    public List<ContradictionDTO> getContradictions(Long patientId) {
        patientService.validatePatientExists(patientId);
        return contradictionRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * Runs rule-based contradiction detection and persists any findings.
     * <p>
     * Rules applied:
     * <ol>
     *   <li>Duplicate active medication – same RxNorm code, two open active periods.</li>
     *   <li>Allergy status conflict – same SNOMED code, two entries with different status.</li>
     * </ol>
     */
    @Transactional
    public List<ContradictionDTO> detectAndSaveContradictions(Long patientId) {
        patientService.validatePatientExists(patientId);
        var patient = patientService.findPatientOrThrow(patientId);
        List<ContradictionDTO> found = new ArrayList<>();

        // --- Rule 1: Duplicate active medications ---
        var medications = medicationRepository.findByPatientIdOrderByStartDateDesc(patientId);
        for (int i = 0; i < medications.size(); i++) {
            for (int j = i + 1; j < medications.size(); j++) {
                Medication a = medications.get(i);
                Medication b = medications.get(j);
                if (a.getRxnormCode() != null && a.getRxnormCode().equals(b.getRxnormCode())) {
                    if ("active".equals(a.getStatus()) && "active".equals(b.getStatus())
                            && !a.getStartDate().equals(b.getStartDate())) {
                        // Two active periods for same medication – possible duplicate
                        Contradiction c = Contradiction.builder()
                            .patient(patient)
                            .conflictCategory("DUPLICATE_ACTIVE_MEDICATION")
                            .conflictDescription("Medication '" + a.getMedicationDescription()
                                + "' appears as active in two separate entries")
                            .evidenceAId(a.getId()).evidenceAType("MEDICATION")
                            .evidenceAText("Active since: " + a.getStartDate())
                            .evidenceADate(a.getStartDate())
                            .evidenceBId(b.getId()).evidenceBType("MEDICATION")
                            .evidenceBText("Active since: " + b.getStartDate())
                            .evidenceBDate(b.getStartDate())
                            .detectionMethod("RULE_BASED")
                            .status("OPEN")
                            .build();
                        contradictionRepository.save(c);
                        found.add(toDTO(c));
                    }
                }
            }
        }

        // --- Rule 2: Allergy status conflict ---
        var allergies = allergyRepository.findByPatientIdOrderByStartDateDesc(patientId);
        for (int i = 0; i < allergies.size(); i++) {
            for (int j = i + 1; j < allergies.size(); j++) {
                Allergy a = allergies.get(i);
                Allergy b = allergies.get(j);
                if (a.getSnomedCode() != null && a.getSnomedCode().equals(b.getSnomedCode())) {
                    if (!a.getStatus().equals(b.getStatus())) {
                        Contradiction c = Contradiction.builder()
                            .patient(patient)
                            .conflictCategory("ALLERGY_STATUS_CONFLICT")
                            .conflictDescription("Allergy '" + a.getAllergyDescription()
                                + "' has conflicting status entries")
                            .evidenceAId(a.getId()).evidenceAType("ALLERGY")
                            .evidenceAText("Status: " + a.getStatus() + " (" + a.getStartDate() + ")")
                            .evidenceADate(a.getStartDate())
                            .evidenceBId(b.getId()).evidenceBType("ALLERGY")
                            .evidenceBText("Status: " + b.getStatus() + " (" + b.getStartDate() + ")")
                            .evidenceBDate(b.getStartDate())
                            .detectionMethod("RULE_BASED")
                            .status("OPEN")
                            .build();
                        contradictionRepository.save(c);
                        found.add(toDTO(c));
                    }
                }
            }
        }

        log.info("Detected {} contradictions for patient {}", found.size(), patientId);
        return found;
    }

    // ---- Mapper ----

    private ContradictionDTO toDTO(Contradiction c) {
        return ContradictionDTO.builder()
            .id(c.getId())
            .patientId(c.getPatient().getId())
            .conflictCategory(c.getConflictCategory())
            .conflictDescription(c.getConflictDescription())
            .evidenceAId(c.getEvidenceAId()).evidenceAType(c.getEvidenceAType())
            .evidenceAText(c.getEvidenceAText()).evidenceADate(c.getEvidenceADate())
            .evidenceBId(c.getEvidenceBId()).evidenceBType(c.getEvidenceBType())
            .evidenceBText(c.getEvidenceBText()).evidenceBDate(c.getEvidenceBDate())
            .detectionMethod(c.getDetectionMethod())
            .status(c.getStatus())
            .createdAt(c.getCreatedAt())
            .build();
    }
}
