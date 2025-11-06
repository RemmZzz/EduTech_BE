package com.edutech.students.api.dto;

import com.edutech.students.domain.SchoolLevel;
import java.time.Instant;

public record StudentMeResponse(
        Long id, Long userId, SchoolLevel schoolLevel, String goal,
        Instant createdAt, Instant updatedAt
) {}
