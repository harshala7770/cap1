package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConditionDTO {
    private Long id;
    private Long patientId;
    private String snomedCode;
    private String conditionDescription;
    private LocalDate startDate;
    private LocalDate stopDate;
    private String status;
}
