package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContradictionDTO {
    private Long id;
    private Long patientId;
    private String conflictCategory;
    private String conflictDescription;
    private Long evidenceAId;
    private String evidenceAType;
    private String evidenceAText;
    private LocalDate evidenceADate;
    private Long evidenceBId;
    private String evidenceBType;
    private String evidenceBText;
    private LocalDate evidenceBDate;
    private String detectionMethod;
    private String status;
    private LocalDateTime createdAt;
}
