package com.clinicqa.repository;

import com.clinicqa.entity.Condition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConditionRepository extends JpaRepository<Condition, Long> {

    Page<Condition> findByPatientIdOrderByStartDateDesc(Long patientId, Pageable pageable);

    List<Condition> findByPatientIdOrderByStartDateDesc(Long patientId);

    @Query("SELECT c FROM Condition c WHERE c.patient.id = :patientId AND c.status = 'active'")
    List<Condition> findActiveByPatientId(@Param("patientId") Long patientId);

    boolean existsByPatientIdAndSnomedCodeAndStartDate(Long patientId, String snomedCode, LocalDate startDate);

    long countByPatientId(Long patientId);
}
