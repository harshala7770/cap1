package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MedicationDTO {
    private Long id;
    private Long patientId;
    private String rxnormCode;
    private String medicationDescription;
    private LocalDate startDate;
    private LocalDate stopDate;
    private String status;
    private String reasonDescription;
    private BigDecimal totalCost;
}
