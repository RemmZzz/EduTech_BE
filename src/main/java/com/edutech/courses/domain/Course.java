package com.edutech.courses.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "courses",
        indexes = {
                @Index(name="idx_courses_title", columnList="title"),
                @Index(name="idx_courses_subject", columnList="subject_id"),
                @Index(name="idx_courses_tutor", columnList="tutor_id"),
                @Index(name="idx_courses_status", columnList="status")
        })
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="tutor_id", nullable=false)
    private Long tutorId;

    @Column(name="subject_id", nullable=false)
    private Long subjectId;

    @Column(nullable=false, length=255)
    private String title;

    @Column(columnDefinition="text")
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name="duration_hours")
    private Integer durationHours;

    @Enumerated(EnumType.STRING)
    @Column(length=20)
    private CourseLevel level;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private CourseStatus status = CourseStatus.DRAFT;

    @Column(name="thumbnail_url", length=255)
    private String thumbnailUrl;

    @CreationTimestamp @Column(name="created_at", updatable=false)
    private Instant createdAt;

    @UpdateTimestamp @Column(name="updated_at")
    private Instant updatedAt;
}
