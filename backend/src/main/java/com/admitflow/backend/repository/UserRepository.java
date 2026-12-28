package com.admitflow.backend.repository;

import com.admitflow.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByIdAndInstitution_Id(
            Long id, Long institutionId);

    Optional<User> findByEmailAndInstitution_Id(
            String email, Long institutionId);

    List<User> findAllByInstitution_Id(Long institutionId);

    boolean existsByEmailAndInstitution_Id(
            String email, Long institutionId);
}