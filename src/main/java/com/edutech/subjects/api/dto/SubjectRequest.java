package com.edutech.subjects.api.dto;

import com.edutech.subjects.domain.SubjectStatus;
import jakarta.validation.constraints.*;

public record SubjectRequest(
        @NotBlank @Size(max=100) String name,
        @NotBlank @Size(max=100) String category,
        String description,
        @Size(max=255) String iconUrl,
        SubjectStatus status  // optional khi update
) {}
