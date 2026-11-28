package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EvaluationRunDTO {
    private String runId;
    private Long patientId;
    private Integer totalQuestions;
    private Integer successCount;
    private Integer failureCount;
    private Double avgRelevanceScore;
    private Double avgFactualAccuracyScore;
    private Double avgCitationScore;
    private String summary;
    private List<EvaluationResultDTO> results;
}
