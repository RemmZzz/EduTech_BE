package com.edutech.courses.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name="course_enrollments",
        uniqueConstraints = @UniqueConstraint(name="uk_enroll_student_course", columnNames={"student_id","course_id"}),
        indexes = {
                @Index(name="idx_enroll_student", columnList="student_id"),
                @Index(name="idx_enroll_course", columnList="course_id")
        })
public class CourseEnrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="student_id", nullable=false)
    private Long studentId;

    @Column(name="course_id", nullable=false)
    private Long courseId;

    @Column(name="enrolled_date")
    private Instant enrolledDate;

    @Column(name="progress_percent")
    private Integer progressPercent;

    @Enumerated(EnumType.STRING)
    @Column(length=20)
    private EnrollmentStatus status;

    @Column(name="certificate_url", length=255)
    private String certificateUrl;
}
