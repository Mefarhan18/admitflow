package com.admitflow.backend.controller;

import com.admitflow.backend.dto.CourseResponse;
import com.admitflow.backend.security.StaffPrincipal;
import com.admitflow.backend.service.CourseService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public List<CourseResponse> getAllCourses(
            @AuthenticationPrincipal StaffPrincipal staff) {

        return courseService.getAllCourses(staff);
    }

    @GetMapping("/{id}")
    public CourseResponse getCourseById(
            @PathVariable Long id,
            @AuthenticationPrincipal StaffPrincipal staff) {

        return courseService.getCourseById(id, staff);
    }
}