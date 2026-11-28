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
public class ProcedureDTO {
    private Long id;
    private Long patientId;
    private String snomedCode;
    private String procedureDescription;
    private LocalDate procedureDate;
    private BigDecimal baseCost;
    private String reasonDescription;
}
