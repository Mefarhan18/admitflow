package com.admitflow.backend.dto;

import java.time.Instant;

public record CourseResponse(
        Long id,
        Long institutionId,
        String name,
        String code,
        String description,
        boolean active,
        Instant createdAt
) {
}