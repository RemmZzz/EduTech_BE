package com.edutech.courses.api.dto;

import com.edutech.courses.domain.CourseLevel;
import com.edutech.courses.domain.CourseStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CourseResponse(
        Long id, Long tutorId, Long subjectId,
        String title, String description,
        BigDecimal price, Integer durationHours,
        CourseLevel level, CourseStatus status,
        String thumbnailUrl, Instant createdAt, Instant updatedAt
) {}
