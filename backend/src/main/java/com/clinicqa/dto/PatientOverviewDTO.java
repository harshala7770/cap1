package com.clinicqa.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientOverviewDTO {
    private PatientDTO patient;
    private long encounterCount;
    private long conditionCount;
    private long medicationCount;
    private long observationCount;
    private long procedureCount;
    private long allergyCount;
    private long documentCount;
    private List<ConditionDTO> activeConditions;
    private List<MedicationDTO> activeMedications;
    private List<AllergyDTO> allergies;
}
