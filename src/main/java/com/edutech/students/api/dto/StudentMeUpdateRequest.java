package com.edutech.students.api.dto;

import com.edutech.students.domain.SchoolLevel;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record StudentMeUpdateRequest(
        SchoolLevel schoolLevel,              // optional
        @Size(max = 5000) String goal,        // optional
        Instant expectedUpdatedAt             // optional: dùng để chống ghi đè
) {}
