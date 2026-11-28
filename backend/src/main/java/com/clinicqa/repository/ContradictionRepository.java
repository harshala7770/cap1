package com.clinicqa.repository;

import com.clinicqa.entity.Contradiction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContradictionRepository extends JpaRepository<Contradiction, Long> {

    List<Contradiction> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    long countByPatientId(Long patientId);
}
