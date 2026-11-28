package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "question_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "question", columnDefinition = "TEXT", nullable = false)
    private String question;

    @Column(name = "answer", columnDefinition = "LONGTEXT")
    private String answer;

    @Column(name = "evidence_ids", columnDefinition = "TEXT")
    private String evidenceIds;

    @Column(name = "has_conflict")
    private Boolean hasConflict = false;

    @Column(name = "insufficient_evidence")
    private Boolean insufficientEvidence = false;

    @Column(name = "limitations", columnDefinition = "TEXT")
    private String limitations;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "asked_at")
    private LocalDateTime askedAt;

    @PrePersist
    protected void onCreate() {
        if (askedAt == null) askedAt = LocalDateTime.now();
    }
}
