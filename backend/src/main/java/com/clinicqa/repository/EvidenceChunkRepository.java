package com.clinicqa.repository;

import com.clinicqa.entity.EvidenceChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvidenceChunkRepository extends JpaRepository<EvidenceChunk, Long> {

    List<EvidenceChunk> findByPatientId(Long patientId);

    List<EvidenceChunk> findByPatientIdAndRecordType(Long patientId, String recordType);

    Optional<EvidenceChunk> findByIdAndPatientId(Long id, Long patientId);

    @Query("SELECT e FROM EvidenceChunk e WHERE e.patient.id = :patientId " +
           "AND LOWER(e.chunkText) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<EvidenceChunk> searchByPatientIdAndKeyword(
        @Param("patientId") Long patientId,
        @Param("keyword") String keyword);

    void deleteByPatientIdAndSourceDocumentId(Long patientId, Long documentId);

    boolean existsByPatientIdAndId(Long patientId, Long id);
}
