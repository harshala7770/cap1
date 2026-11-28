package com.clinicqa.repository;

import com.clinicqa.entity.MedicalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, Long> {

    List<MedicalDocument> findByPatientIdOrderByUploadDateDesc(Long patientId);

    List<MedicalDocument> findByPatientIdAndStatus(Long patientId, MedicalDocument.DocumentStatus status);

    boolean existsByPatientIdAndId(Long patientId, Long documentId);
}
