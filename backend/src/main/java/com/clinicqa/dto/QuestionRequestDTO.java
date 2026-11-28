package com.clinicqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class QuestionRequestDTO {
    @NotBlank(message = "Question cannot be blank")
    @Size(min = 5, max = 2000, message = "Question must be between 5 and 2000 characters")
    private String question;

    private Integer maxEvidence = 10;
}
