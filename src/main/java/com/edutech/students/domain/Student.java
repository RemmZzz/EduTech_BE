package com.edutech.students.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "students",
        indexes = {
                @Index(name="idx_students_user", columnList="user_id"),
                @Index(name="idx_students_updated", columnList="updated_at")
        })
@EntityListeners(AuditingEntityListener.class)
public class Student {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id", nullable=false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name="school_level", length=20)
    private SchoolLevel schoolLevel;

    @Column(columnDefinition = "text")
    private String goal;

    @CreatedDate
    @Column(name="created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name="updated_at")
    private Instant updatedAt;
}
