package com.clinicqa.repository;

import com.clinicqa.entity.Procedure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcedureRepository extends JpaRepository<Procedure, Long> {

    Page<Procedure> findByPatientIdOrderByProcedureDateDesc(Long patientId, Pageable pageable);

    List<Procedure> findByPatientIdOrderByProcedureDateDesc(Long patientId);

    long countByPatientId(Long patientId);
}
