package com.edutech.courses.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name="course_lessons",
        indexes = {
                @Index(name="idx_lessons_course", columnList="course_id"),
                @Index(name="idx_lessons_order", columnList="course_id,order_index")
        })
public class CourseLesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="course_id", nullable=false)
    private Long courseId;

    @Column(nullable=false, length=255)
    private String title;

    @Column(name="video_url", length=255)
    private String videoUrl;

    @Column(columnDefinition="text")
    private String content;

    @Column(name="order_index")
    private Integer orderIndex;

    @CreationTimestamp @Column(name="created_at", updatable=false)
    private Instant createdAt;
}
