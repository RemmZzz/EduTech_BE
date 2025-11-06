package com.edutech.courses.api.dto;

import java.time.Instant;

public record LessonResponse(
        Long id, Long courseId, String title, String videoUrl,
        String content, Integer orderIndex, Instant createdAt
) {}
