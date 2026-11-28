package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "encounters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Encounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "synthea_id", unique = true, length = 100)
    private String syntheaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "encounter_class", length = 100)
    private String encounterClass;

    @Column(name = "encounter_code", length = 50)
    private String encounterCode;

    @Column(name = "encounter_description", length = 500)
    private String encounterDescription;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "stop_date")
    private LocalDateTime stopDate;

    @Column(name = "organization", length = 500)
    private String organization;

    @Column(name = "provider", length = 500)
    private String provider;

    @Column(name = "payer", length = 500)
    private String payer;

    @Column(name = "base_encounter_cost", precision = 12, scale = 2)
    private BigDecimal baseEncounterCost;

    @Column(name = "total_claim_cost", precision = 12, scale = 2)
    private BigDecimal totalClaimCost;

    @Column(name = "payer_coverage", precision = 12, scale = 2)
    private BigDecimal payerCoverage;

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
