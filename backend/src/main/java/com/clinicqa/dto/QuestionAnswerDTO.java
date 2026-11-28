package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionAnswerDTO {
    private String question;
    private String answer;
    private List<Long> evidenceIds;
    private List<EvidenceDTO> evidence;
    private String evidenceSummary;
    private String limitations;
    private Boolean hasConflict;
    private Boolean insufficientEvidence;
    private Double confidenceScore;
    private Boolean aiEnabled;
    private String aiModel;
}
