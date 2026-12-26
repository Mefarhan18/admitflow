package com.admitflow.backend.repository;

import com.admitflow.backend.entity.AdmissionCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdmissionCycleRepository
        extends JpaRepository<AdmissionCycle, Long> {

    Optional<AdmissionCycle> findByIdAndInstitution_Id(
            Long id, Long institutionId);

    List<AdmissionCycle> findAllByInstitution_Id(
            Long institutionId);

    List<AdmissionCycle> findAllByInstitution_IdAndActiveTrue(
            Long institutionId);

    boolean existsByNameAndInstitution_Id(
            String name, Long institutionId);
}