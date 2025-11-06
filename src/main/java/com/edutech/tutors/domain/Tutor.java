package com.edutech.tutors.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "tutors",
        indexes = {
                @Index(name = "idx_tutors_user", columnList = "user_id"),
                @Index(name = "idx_tutors_approved", columnList = "approved"),
                @Index(name = "idx_tutors_mode", columnList = "teaching_mode"),
                @Index(name = "idx_tutors_rate", columnList = "hourly_rate")
        })
@EntityListeners(AuditingEntityListener.class)
public class Tutor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(columnDefinition = "text")
    private String bio;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(length = 255)
    private String degree;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(length = 255)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "teaching_mode", length = 10)
    private TeachingMode teachingMode;

    private Boolean approved = Boolean.FALSE;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
