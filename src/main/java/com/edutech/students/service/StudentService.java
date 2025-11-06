package com.edutech.students.service;

import com.edutech.students.api.dto.*;

public interface StudentService {
    StudentMeResponse getMe(Long userId);
    StudentMeResponse updateMe(Long userId, StudentMeUpdateRequest req);
}