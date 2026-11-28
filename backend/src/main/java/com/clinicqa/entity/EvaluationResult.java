package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_results", indexes = {
    @Index(name = "idx_eval_patient", columnList = "patient_id"),
    @Index(name = "idx_eval_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "question", columnDefinition = "TEXT")
    private String question;

    @Column(name = "expected_answer", columnDefinition = "TEXT")
    private String expectedAnswer;

    @Column(name = "generated_answer", columnDefinition = "TEXT")
    private String generatedAnswer;

    @Column(name = "evidence_count")
    private Integer evidenceCount;

    @Column(name = "has_conflict")
    private Boolean hasConflict;

    @Column(name = "insufficient_evidence")
    private Boolean insufficientEvidence;

    @Column(name = "relevance_score")
    private Double relevanceScore;

    @Column(name = "factual_accuracy_score")
    private Double factualAccuracyScore;

    @Column(name = "citation_score")
    private Double citationScore;

    @Column(name = "evaluation_notes", columnDefinition = "TEXT")
    private String evaluationNotes;

    @Column(name = "run_id")
    private String runId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
