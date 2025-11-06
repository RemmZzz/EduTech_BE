package com.edutech.courses.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ProgressRequest(
        @Min(0) @Max(100) Integer progressPercent
) {}
