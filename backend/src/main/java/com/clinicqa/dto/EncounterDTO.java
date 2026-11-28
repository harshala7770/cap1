package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EncounterDTO {
    private Long id;
    private Long patientId;
    private String encounterClass;
    private String encounterCode;
    private String encounterDescription;
    private LocalDateTime startDate;
    private LocalDateTime stopDate;
    private String organization;
    private String provider;
    private String reasonDescription;
    private BigDecimal totalClaimCost;
}
