package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ObservationDTO {
    private Long id;
    private Long patientId;
    private String loincCode;
    private String observationDescription;
    private String observationValue;
    private Double observationValueNumeric;
    private String unit;
    private String observationType;
    private LocalDateTime observationDate;
    private Boolean isAbnormal;
    private Double referenceRangeLow;
    private Double referenceRangeHigh;
}
