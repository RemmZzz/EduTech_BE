package com.edutech.courses.repository;

import com.edutech.courses.domain.CourseEnrollment;
import com.edutech.courses.domain.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Long> {
    Optional<CourseEnrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);
    long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);
}
