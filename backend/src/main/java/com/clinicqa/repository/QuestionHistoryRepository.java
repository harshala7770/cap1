package com.clinicqa.repository;

import com.clinicqa.entity.QuestionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionHistoryRepository extends JpaRepository<QuestionHistory, Long> {

    Page<QuestionHistory> findByPatientIdOrderByAskedAtDesc(Long patientId, Pageable pageable);
}
