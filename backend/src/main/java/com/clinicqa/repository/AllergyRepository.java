package com.clinicqa.repository;

import com.clinicqa.entity.Allergy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AllergyRepository extends JpaRepository<Allergy, Long> {

    List<Allergy> findByPatientIdOrderByStartDateDesc(Long patientId);

    boolean existsByPatientIdAndSnomedCodeAndStartDate(Long patientId, String snomedCode, LocalDate startDate);

    long countByPatientId(Long patientId);
}
