package com.admitflow.backend.service;

import com.admitflow.backend.dto.CourseResponse;
import com.admitflow.backend.entity.Course;
import com.admitflow.backend.repository.CourseRepository;
import com.admitflow.backend.security.StaffPrincipal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    public List<CourseResponse> getAllCourses(StaffPrincipal staff) {
        return courseRepository
                .findAllByInstitution_Id(staff.getInstitutionId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CourseResponse getCourseById(
            Long courseId, StaffPrincipal staff) {

        Course course = courseRepository
                .findByIdAndInstitution_Id(
                        courseId, staff.getInstitutionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"));

        return toResponse(course);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getInstitution().getId(),
                course.getName(),
                course.getCode(),
                course.getDescription(),
                course.isActive(),
                course.getCreatedAt()
        );
    }
}