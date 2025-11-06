package com.edutech.enrollments.service.impl;

import com.edutech.enrollments.api.dto.EnrollmentMeResponse;
import com.edutech.enrollments.repository.EnrollmentQueryRepository;
import com.edutech.enrollments.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentQueryRepository repo;

    @Override
    @Transactional(readOnly = true)
    public Page<EnrollmentMeResponse> myEnrollments(Long studentUserId, Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "enrolledDate"));
        }
        return repo.findMyEnrollments(studentUserId, pageable);
    }
}
