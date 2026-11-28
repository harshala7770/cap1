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
public class EvidenceDTO {
    private Long id;
    private Long patientId;
    private String recordType;
    private Long sourceRecordId;
    private String sourceDocumentName;
    private String chunkText;
    private String clinicalValue;
    private String unit;
    private LocalDate recordDate;
    private Double relevanceScore;
}
