package com.clinicqa.repository;

import com.clinicqa.entity.Observation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    Page<Observation> findByPatientIdOrderByObservationDateDesc(Long patientId, Pageable pageable);

    List<Observation> findByPatientIdOrderByObservationDateDesc(Long patientId);

    @Query("SELECT o FROM Observation o WHERE o.patient.id = :patientId " +
           "AND (LOWER(o.observationDescription) LIKE LOWER(CONCAT('%', :desc, '%')) " +
           "OR o.loincCode = :desc) " +
           "ORDER BY o.observationDate ASC")
    List<Observation> findByPatientIdAndDescriptionOrderByDate(
        @Param("patientId") Long patientId,
        @Param("desc") String desc);

    @Query("SELECT DISTINCT o.observationDescription FROM Observation o WHERE o.patient.id = :patientId ORDER BY o.observationDescription")
    List<String> findDistinctDescriptionsByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT o FROM Observation o WHERE o.patient.id = :patientId " +
           "AND o.observationDate BETWEEN :from AND :to ORDER BY o.observationDate DESC")
    List<Observation> findByPatientIdAndDateRange(
        @Param("patientId") Long patientId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to);

    long countByPatientId(Long patientId);
}
