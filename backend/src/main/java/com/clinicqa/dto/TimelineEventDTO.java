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
public class TimelineEventDTO {
    private Long id;
    private LocalDate eventDate;
    /** Event type discriminator: ENCOUNTER, CONDITION, MEDICATION, OBSERVATION, PROCEDURE, DOCUMENT */
    private String eventType;
    private String title;
    private String description;
    private String subType;
    private String status;
    private Long sourceId;
    private String value;
    private String unit;
}
