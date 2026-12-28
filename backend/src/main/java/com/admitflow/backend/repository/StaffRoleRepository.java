package com.admitflow.backend.repository;

import com.admitflow.backend.entity.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StaffRoleRepository
        extends JpaRepository<StaffRole, Long> {

    Optional<StaffRole> findByName(String name);
}