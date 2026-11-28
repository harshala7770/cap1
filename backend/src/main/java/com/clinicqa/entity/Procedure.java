package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "procedures")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Procedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encounter_id")
    private Encounter encounter;

    @Column(name = "snomed_code", length = 50)
    private String snomedCode;

    @Column(name = "procedure_description", length = 1000)
    private String procedureDescription;

    @Column(name = "procedure_date")
    private LocalDate procedureDate;

    @Column(name = "base_cost", precision = 12, scale = 2)
    private BigDecimal baseCost;

    @Column(name = "reason_code", length = 50)
    private String reasonCode;

    @Column(name = "reason_description", length = 500)
    private String reasonDescription;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
