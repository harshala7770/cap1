package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contradictions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contradiction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "conflict_category", length = 100)
    private String conflictCategory;

    @Column(name = "conflict_description", columnDefinition = "TEXT")
    private String conflictDescription;

    @Column(name = "evidence_a_id")
    private Long evidenceAId;

    @Column(name = "evidence_a_type", length = 100)
    private String evidenceAType;

    @Column(name = "evidence_a_text", columnDefinition = "TEXT")
    private String evidenceAText;

    @Column(name = "evidence_a_date")
    private LocalDate evidenceADate;

    @Column(name = "evidence_b_id")
    private Long evidenceBId;

    @Column(name = "evidence_b_type", length = 100)
    private String evidenceBType;

    @Column(name = "evidence_b_text", columnDefinition = "TEXT")
    private String evidenceBText;

    @Column(name = "evidence_b_date")
    private LocalDate evidenceBDate;

    @Column(name = "detection_method", length = 100)
    private String detectionMethod;

    @Column(name = "status", length = 50)
    private String status = "OPEN";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
