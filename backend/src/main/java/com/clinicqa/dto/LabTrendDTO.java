package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LabTrendDTO {
    private String observationName;
    private String unit;
    private List<DataPoint> dataPoints;
    private Double firstValue;
    private Double lastValue;
    private Double absoluteChange;
    private Double percentageChange;
    /** Trend direction: INCREASING, DECREASING, STABLE, INSUFFICIENT_DATA */
    private String trend;
    private Boolean hasTrend;
    private String message;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DataPoint {
        private LocalDateTime date;
        private Double value;
        private String rawValue;
        private String unit;
    }
}
