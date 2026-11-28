package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EvaluationResultDTO {
    private Long id;
    private Long patientId;
    private String question;
    private String expectedAnswer;
    private String generatedAnswer;
    private Integer evidenceCount;
    private Boolean hasConflict;
    private Boolean insufficientEvidence;
    private Double relevanceScore;
    private Double factualAccuracyScore;
    private Double citationScore;
    private String evaluationNotes;
    private String runId;
    private LocalDateTime createdAt;
}
