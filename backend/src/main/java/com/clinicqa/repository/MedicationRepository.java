package com.clinicqa.repository;

import com.clinicqa.entity.Medication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

    Page<Medication> findByPatientIdOrderByStartDateDesc(Long patientId, Pageable pageable);

    List<Medication> findByPatientIdOrderByStartDateDesc(Long patientId);

    @Query("SELECT m FROM Medication m WHERE m.patient.id = :patientId AND m.status = 'active'")
    List<Medication> findActiveByPatientId(@Param("patientId") Long patientId);

    boolean existsByPatientIdAndRxnormCodeAndStartDate(Long patientId, String rxnormCode, LocalDate startDate);

    long countByPatientId(Long patientId);
}
