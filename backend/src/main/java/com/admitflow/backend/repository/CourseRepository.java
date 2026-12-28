package com.admitflow.backend.repository;

import com.admitflow.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository
        extends JpaRepository<Course, Long> {

    Optional<Course> findByIdAndInstitution_Id(
            Long id, Long institutionId);

    List<Course> findAllByInstitution_Id(Long institutionId);

    Optional<Course> findByCodeAndInstitution_Id(
            String code, Long institutionId);

    boolean existsByCodeAndInstitution_Id(
            String code, Long institutionId);
}