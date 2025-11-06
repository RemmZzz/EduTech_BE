package com.edutech.subjects.api.dto;

import com.edutech.subjects.domain.SubjectStatus;

public record SubjectSearch(
        String keyword,     // tìm name/description
        String category,
        SubjectStatus status
) {}
