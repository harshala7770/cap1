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
public class MedicalDocumentDTO {
    private Long id;
    private Long patientId;
    private String originalFilename;
    private String documentType;
    private LocalDate documentDate;
    private String status;
    private Long fileSize;
    private LocalDateTime uploadDate;
    private LocalDateTime processedDate;
    private String errorMessage;
    // Note: extractedText is intentionally excluded from listing DTO for size
}
