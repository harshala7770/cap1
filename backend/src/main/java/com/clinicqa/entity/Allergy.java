package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "allergies",
    uniqueConstraints = @UniqueConstraint(columnNames = {"patient_id", "snomed_code", "start_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Allergy {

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

    @Column(name = "allergy_description", length = 500)
    private String allergyDescription;

    @Column(name = "allergy_type", length = 100)
    private String allergyType;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "reaction_code", length = 50)
    private String reactionCode;

    @Column(name = "reaction_description", length = 500)
    private String reactionDescription;

    @Column(name = "severity", length = 50)
    private String severity;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "stop_date")
    private LocalDate stopDate;

    @Column(name = "status", length = 50)
    private String status = "active";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
