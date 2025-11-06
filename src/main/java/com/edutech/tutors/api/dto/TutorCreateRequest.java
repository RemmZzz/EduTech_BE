package com.edutech.tutors.api.dto;

import com.edutech.tutors.domain.TeachingMode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TutorCreateRequest(
        @NotNull Long userId,
        @Size(max = 4000) String bio,
        @Min(0) Integer experienceYears,
        @Size(max = 255) String degree,
        @NotNull @DecimalMin("0.0") BigDecimal hourlyRate,
        @Size(max = 255) String address,
        @NotNull TeachingMode teachingMode
) {}
