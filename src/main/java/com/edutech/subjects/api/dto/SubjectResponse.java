package com.edutech.subjects.api.dto;

import com.edutech.subjects.domain.SubjectStatus;
import java.time.Instant;

public record SubjectResponse(
        Long id, String name, String category, String description,
        String iconUrl, SubjectStatus status, Instant createdAt
) {}
