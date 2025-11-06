package com.edutech.enrollments.api;

import com.edutech.enrollments.api.dto.EnrollmentMeResponse;
import com.edutech.enrollments.service.EnrollmentService;
import com.edutech.security.AuthFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping // base rỗng để mapping path tuyệt đối ở method
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService service;
    private final AuthFacade auth;

    @GetMapping("/enrollments/me")
    public Page<EnrollmentMeResponse> myEnrollments(
            @PageableDefault(size = 12, sort = "enrolledDate", direction = Sort.Direction.DESC)
            Pageable pageable) {
        Long uid = auth.userId();
        if (uid == null) throw new IllegalStateException("Không xác định user từ token.");
        return service.myEnrollments(uid, pageable);
    }
}
