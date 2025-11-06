package com.edutech.tutors.api.dto;

import com.edutech.tutors.domain.TeachingMode;

import java.math.BigDecimal;

public record TutorSearchRequest(
        String keyword,
        Integer minYears,
        Integer maxYears,
        BigDecimal minRate,
        BigDecimal maxRate,
        TeachingMode teachingMode,
        Boolean approved
) {}
