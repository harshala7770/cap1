package com.clinicqa.repository;

import com.clinicqa.entity.EvaluationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationResultRepository extends JpaRepository<EvaluationResult, Long> {
    List<EvaluationResult> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<EvaluationResult> findByRunIdOrderByCreatedAtDesc(String runId);
    List<EvaluationResult> findTop50ByOrderByCreatedAtDesc();
}
