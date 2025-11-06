package com.edutech.enrollments.service;

import com.edutech.enrollments.api.dto.EnrollmentMeResponse;
import org.springframework.data.domain.*;

public interface EnrollmentService {
    Page<EnrollmentMeResponse> myEnrollments(Long studentUserId, Pageable pageable);
}
