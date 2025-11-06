package com.edutech.students.service.impl;

import com.edutech.students.api.dto.*;
import com.edutech.students.domain.*;
import com.edutech.students.repository.StudentRepository;
import com.edutech.students.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private final StudentRepository repo;

    private static StudentMeResponse toRes(Student s) {
        return new StudentMeResponse(
                s.getId(), s.getUserId(), s.getSchoolLevel(), s.getGoal(),
                s.getCreatedAt(), s.getUpdatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "students.me", key = "#userId")
    public StudentMeResponse getMe(Long userId) {
        Student s = repo.findFirstByUserId(userId)
                .orElseGet(() -> repo.save(Student.builder()
                        .userId(userId).build()));
        return toRes(s);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "students.me", key = "#userId")
    public StudentMeResponse updateMe(Long userId, StudentMeUpdateRequest r) {
        Student s = repo.findFirstByUserId(userId)
                .orElseGet(() -> repo.save(Student.builder().userId(userId).build()));

        // chống ghi đè nếu FE gửi expectedUpdatedAt
        if (r.expectedUpdatedAt() != null && s.getUpdatedAt() != null
                && !s.getUpdatedAt().equals(r.expectedUpdatedAt())) {
            throw new IllegalStateException("Hồ sơ đã thay đổi, vui lòng tải lại trước khi cập nhật.");
        }

        if (r.schoolLevel() != null) s.setSchoolLevel(r.schoolLevel());
        if (r.goal() != null)        s.setGoal(r.goal());

        return toRes(repo.save(s));
    }
}