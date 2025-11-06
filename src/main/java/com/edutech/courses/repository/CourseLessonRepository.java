package com.edutech.courses.repository;

import com.edutech.courses.domain.CourseLesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseLessonRepository extends JpaRepository<CourseLesson, Long> {
    List<CourseLesson> findByCourseIdOrderByOrderIndexAsc(Long courseId);
}
