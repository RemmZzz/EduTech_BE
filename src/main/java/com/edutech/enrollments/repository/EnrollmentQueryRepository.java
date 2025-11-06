package com.edutech.enrollments.repository;

import com.edutech.enrollments.api.dto.EnrollmentMeResponse;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface EnrollmentQueryRepository extends JpaRepository<com.edutech.courses.domain.CourseEnrollment, Long> {

    @Query("""
        select new com.edutech.enrollments.api.dto.EnrollmentMeResponse(
            e.id, c.id, c.title, c.thumbnailUrl, c.tutorId, c.subjectId,
            e.progressPercent, e.status, e.enrolledDate
        )
        from CourseEnrollment e
        join Course c on c.id = e.courseId
        where e.studentId = :studentId
        order by e.enrolledDate desc
    """)
    Page<EnrollmentMeResponse> findMyEnrollments(@Param("studentId") Long studentId, Pageable pageable);
}
