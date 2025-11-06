package com.edutech.courses.api.dto;

import com.edutech.courses.domain.CourseLevel;
import com.edutech.courses.domain.CourseStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CourseRequest(
        Long tutorId,                 // Admin có thể set, tutor tự tạo thì bỏ -> lấy từ token
        @NotNull Long subjectId,
        @NotBlank @Size(max=255) String title,
        String description,
        @PositiveOrZero BigDecimal price,
        @PositiveOrZero Integer durationHours,
        CourseLevel level,
        String thumbnailUrl,
        CourseStatus status           // optional khi update
) {}
