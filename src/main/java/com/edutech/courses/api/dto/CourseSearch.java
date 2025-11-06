package com.edutech.courses.api.dto;

import com.edutech.courses.domain.CourseLevel;
import com.edutech.courses.domain.CourseStatus;
import java.math.BigDecimal;

public record CourseSearch(
        String keyword,
        Long subjectId,
        Long tutorId,
        CourseLevel level,
        CourseStatus status,     // admin mới tác động; public luôn PUBLISHED
        BigDecimal minPrice,
        BigDecimal maxPrice
) {}
