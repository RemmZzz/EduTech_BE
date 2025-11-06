package com.edutech.courses.service;

import com.edutech.courses.api.dto.*;
import org.springframework.data.domain.*;

import java.util.List;

public interface CourseService {
    Page<CourseResponse> search(CourseSearch req, Pageable p, boolean isAdmin);
    CourseResponse getById(Long id, Long callerUserId, boolean isAdmin);
    Long create(CourseRequest req, Long callerUserId, boolean isAdmin);
    void update(Long id, CourseRequest req, Long callerUserId, boolean isAdmin);
    void publish(Long id, Long callerUserId, boolean isAdmin);
    void archive(Long id, Long callerUserId, boolean isAdmin);

    // lessons
    List<LessonResponse> listLessons(Long courseId, boolean publicOnly);
    Long addLesson(Long courseId, LessonRequest req, Long callerUserId, boolean isAdmin);
    void updateLesson(Long courseId, Long lessonId, LessonRequest req, Long callerUserId, boolean isAdmin);
    void deleteLesson(Long courseId, Long lessonId, Long callerUserId, boolean isAdmin);

    // enrollment & progress
    void enroll(Long courseId, Long studentUserId);
    void updateProgress(Long courseId, Long studentUserId, Integer percent);
}
