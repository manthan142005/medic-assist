package com.mediassist.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for PrescriptionAmendment entity operations.
 */
@Repository
public interface PrescriptionAmendmentRepository extends JpaRepository<PrescriptionAmendment, Long> {

    List<PrescriptionAmendment> findAllByPrescriptionIdOrderByCreatedAtDesc(Long prescriptionId);
}

