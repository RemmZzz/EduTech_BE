package com.edutech.courses.service.impl;

import com.edutech.courses.api.dto.*;
import com.edutech.courses.domain.*;
import com.edutech.courses.repository.*;
import com.edutech.courses.repository.spec.CourseSpecs;
import com.edutech.courses.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepo;
    private final CourseLessonRepository lessonRepo;
    private final CourseEnrollmentRepository enrollRepo;

    private static CourseResponse toRes(Course c) {
        return new CourseResponse(
                c.getId(), c.getTutorId(), c.getSubjectId(),
                c.getTitle(), c.getDescription(),
                c.getPrice(), c.getDurationHours(),
                c.getLevel(), c.getStatus(),
                c.getThumbnailUrl(), c.getCreatedAt(), c.getUpdatedAt()
        );
    }

    private static LessonResponse toRes(CourseLesson l) {
        return new LessonResponse(l.getId(), l.getCourseId(), l.getTitle(), l.getVideoUrl(),
                l.getContent(), l.getOrderIndex(), l.getCreatedAt());
    }

    @Override @Transactional(readOnly = true)
    public Page<CourseResponse> search(CourseSearch r, Pageable p, boolean isAdmin) {
        if (p.getSort().isUnsorted()) {
            p = PageRequest.of(p.getPageNumber(), p.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        Specification<Course> spec = Specification.allOf(
                CourseSpecs.keyword(r.keyword()),
                CourseSpecs.subject(r.subjectId()),
                CourseSpecs.tutor(r.tutorId()),
                CourseSpecs.level(r.level()),
                isAdmin ? CourseSpecs.status(r.status()) : CourseSpecs.status(CourseStatus.PUBLISHED),
                CourseSpecs.priceBetween(r.minPrice(), r.maxPrice())
        );
        return courseRepo.findAll(spec, p).map(CourseServiceImpl::toRes);
    }

    @Override @Transactional(readOnly = true)
    public CourseResponse getById(Long id, Long callerUserId, boolean isAdmin) {
        Course c = isAdmin
                ? courseRepo.findById(id).orElseThrow()
                : courseRepo.findByIdAndStatus(id, CourseStatus.PUBLISHED)
                .orElseGet(() -> courseRepo.findById(id)
                        .filter(x -> x.getTutorId().equals(callerUserId)) // tutor owner vẫn xem được
                        .orElseThrow());
        return toRes(c);
    }

    @Override @Transactional
    public Long create(CourseRequest r, Long callerUserId, boolean isAdmin) {
        Long tutorId = isAdmin && r.tutorId()!=null ? r.tutorId() : callerUserId;
        Course c = Course.builder()
                .tutorId(tutorId)
                .subjectId(r.subjectId())
                .title(r.title().trim())
                .description(r.description())
                .price(r.price())
                .durationHours(r.durationHours())
                .level(r.level())
                .thumbnailUrl(r.thumbnailUrl())
                .status(CourseStatus.DRAFT)
                .build();
        return courseRepo.save(c).getId();
    }

    private void ensureOwnerOrAdmin(Course c, Long userId, boolean isAdmin) {
        if (isAdmin) return;
        if (!c.getTutorId().equals(userId)) throw new IllegalStateException("Bạn không phải chủ sở hữu khoá học.");
    }

    @Override @Transactional
    public void update(Long id, CourseRequest r, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(id).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);

        c.setSubjectId(r.subjectId());
        c.setTitle(r.title().trim());
        c.setDescription(r.description());
        c.setPrice(r.price());
        c.setDurationHours(r.durationHours());
        c.setLevel(r.level());
        c.setThumbnailUrl(r.thumbnailUrl());
        if (r.status()!=null) c.setStatus(r.status()); // chỉ cho Admin/Tutor owner đổi; đã check trên
    }

    @Override @Transactional
    public void publish(Long id, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(id).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);
        c.setStatus(CourseStatus.PUBLISHED);
    }

    @Override @Transactional
    public void archive(Long id, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(id).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);
        c.setStatus(CourseStatus.ARCHIVED);
    }

    // ---------- Lessons ----------
    @Override @Transactional(readOnly = true)
    public List<LessonResponse> listLessons(Long courseId, boolean publicOnly) {
        if (publicOnly) {
            courseRepo.findByIdAndStatus(courseId, CourseStatus.PUBLISHED).orElseThrow();
        }
        return lessonRepo.findByCourseIdOrderByOrderIndexAsc(courseId).stream().map(CourseServiceImpl::toRes).toList();
    }

    @Override @Transactional
    public Long addLesson(Long courseId, LessonRequest r, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);
        CourseLesson l = CourseLesson.builder()
                .courseId(courseId)
                .title(r.title().trim())
                .videoUrl(r.videoUrl())
                .content(r.content())
                .orderIndex(r.orderIndex())
                .build();
        return lessonRepo.save(l).getId();
    }

    @Override @Transactional
    public void updateLesson(Long courseId, Long lessonId, LessonRequest r, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);
        CourseLesson l = lessonRepo.findById(lessonId).orElseThrow();
        if (!l.getCourseId().equals(courseId)) throw new IllegalArgumentException("Lesson không thuộc khoá học.");
        l.setTitle(r.title().trim());
        l.setVideoUrl(r.videoUrl());
        l.setContent(r.content());
        l.setOrderIndex(r.orderIndex());
    }

    @Override @Transactional
    public void deleteLesson(Long courseId, Long lessonId, Long callerUserId, boolean isAdmin) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        ensureOwnerOrAdmin(c, callerUserId, isAdmin);
        CourseLesson l = lessonRepo.findById(lessonId).orElseThrow();
        if (!l.getCourseId().equals(courseId)) throw new IllegalArgumentException("Lesson không thuộc khoá học.");
        lessonRepo.delete(l);
    }

    // ---------- Enrollment & Progress ----------
    @Override @Transactional
    public void enroll(Long courseId, Long studentUserId) {
        Course c = courseRepo.findByIdAndStatus(courseId, CourseStatus.PUBLISHED).orElseThrow();
        enrollRepo.findByCourseIdAndStudentId(courseId, studentUserId).ifPresent(e -> {
            throw new IllegalStateException("Bạn đã đăng ký khoá này.");
        });
        enrollRepo.save(CourseEnrollment.builder()
                .courseId(c.getId())
                .studentId(studentUserId)
                .enrolledDate(Instant.now())
                .progressPercent(0)
                .status(EnrollmentStatus.ONGOING)
                .build());
    }

    @Override @Transactional
    public void updateProgress(Long courseId, Long studentUserId, Integer percent) {
        CourseEnrollment e = enrollRepo.findByCourseIdAndStudentId(courseId, studentUserId)
                .orElseThrow(() -> new IllegalStateException("Bạn chưa đăng ký khoá này."));
        e.setProgressPercent(percent);
        if (percent != null && percent >= 100) {
            e.setStatus(EnrollmentStatus.COMPLETED);
            // certificate_url có thể được set bởi 1 service tạo chứng chỉ – để trống tại đây
        } else {
            e.setStatus(EnrollmentStatus.ONGOING);
        }
    }
}
