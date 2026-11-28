package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "evidence_chunks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvidenceChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "chunk_text", columnDefinition = "TEXT", nullable = false)
    private String chunkText;

    @Column(name = "record_type", length = 100)
    private String recordType;

    @Column(name = "source_record_id")
    private Long sourceRecordId;

    @Column(name = "source_document_id")
    private Long sourceDocumentId;

    @Column(name = "source_document_name", length = 500)
    private String sourceDocumentName;

    @Column(name = "clinical_value", length = 500)
    private String clinicalValue;

    @Column(name = "unit", length = 100)
    private String unit;

    @Column(name = "record_date")
    private LocalDate recordDate;

    @Column(name = "vector_id", length = 255)
    private String vectorId;

    @Column(name = "relevance_score")
    private Double relevanceScore;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
