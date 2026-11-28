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
public class AllergyDTO {
    private Long id;
    private Long patientId;
    private String allergyDescription;
    private String allergyType;
    private String category;
    private String reactionDescription;
    private String severity;
    private LocalDate startDate;
    private String status;
}
