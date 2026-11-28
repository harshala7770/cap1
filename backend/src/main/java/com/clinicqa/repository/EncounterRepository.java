package com.clinicqa.repository;

import com.clinicqa.entity.Encounter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EncounterRepository extends JpaRepository<Encounter, Long> {

    Optional<Encounter> findBySyntheaId(String syntheaId);

    boolean existsBySyntheaId(String syntheaId);

    Page<Encounter> findByPatientIdOrderByStartDateDesc(Long patientId, Pageable pageable);

    List<Encounter> findByPatientIdOrderByStartDateDesc(Long patientId);

    @Query("SELECT e FROM Encounter e WHERE e.patient.id = :patientId " +
           "AND e.startDate >= :from AND e.startDate <= :to ORDER BY e.startDate DESC")
    List<Encounter> findByPatientIdAndDateRange(
        @Param("patientId") Long patientId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to);

    long countByPatientId(Long patientId);
}
