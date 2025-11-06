package com.edutech.tutors.api.dto;

import com.edutech.tutors.domain.TeachingMode;
import java.math.BigDecimal;
import java.time.Instant;

public record TutorResponse(
        Long id, Long userId, String bio, Integer experienceYears,
        String degree, BigDecimal hourlyRate, String address,
        TeachingMode teachingMode, Boolean approved,
        Instant createdAt, Instant updatedAt
) {}
