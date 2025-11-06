package com.edutech.enrollments.api.dto;

import com.edutech.courses.domain.EnrollmentStatus;
import java.time.Instant;

public record EnrollmentMeResponse(
        Long enrollmentId,
        Long courseId,
        String courseTitle,
        String courseThumbnailUrl,
        Long tutorId,
        Long subjectId,
        Integer progressPercent,
        EnrollmentStatus status,
        Instant enrolledDate
) {}
