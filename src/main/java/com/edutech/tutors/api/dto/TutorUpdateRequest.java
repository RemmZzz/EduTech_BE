package com.edutech.tutors.api.dto;

import com.edutech.tutors.domain.TeachingMode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TutorUpdateRequest(
        @Size(max = 4000) String bio,
        @Min(0) Integer experienceYears,
        @Size(max = 255) String degree,
        @DecimalMin("0.0") BigDecimal hourlyRate,
        @Size(max = 255) String address,
        TeachingMode teachingMode
) {}
