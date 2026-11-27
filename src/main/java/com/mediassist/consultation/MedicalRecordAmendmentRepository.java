package com.mediassist.consultation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for MedicalRecordAmendment entity operations.
 */
@Repository
public interface MedicalRecordAmendmentRepository extends JpaRepository<MedicalRecordAmendment, Long> {

    List<MedicalRecordAmendment> findAllByMedicalRecordIdOrderByCreatedAtDesc(Long medicalRecordId);
}

