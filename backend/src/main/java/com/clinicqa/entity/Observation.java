package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "observations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encounter_id")
    private Encounter encounter;

    @Column(name = "loinc_code", length = 50)
    private String loincCode;

    @Column(name = "observation_description", length = 500)
    private String observationDescription;

    @Column(name = "observation_value", length = 500)
    private String observationValue;

    @Column(name = "observation_value_numeric")
    private Double observationValueNumeric;

    @Column(name = "unit", length = 100)
    private String unit;

    @Column(name = "observation_type", length = 100)
    private String observationType;

    @Column(name = "observation_date")
    private LocalDateTime observationDate;

    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Column(name = "reference_range_low")
    private Double referenceRangeLow;

    @Column(name = "reference_range_high")
    private Double referenceRangeHigh;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
