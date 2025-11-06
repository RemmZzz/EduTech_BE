package com.edutech.subjects.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "subjects",
        indexes = {
                @Index(name="idx_subjects_name", columnList="name"),
                @Index(name="idx_subjects_category", columnList="category"),
                @Index(name="idx_subjects_status", columnList="status")
        })
public class Subject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=100)
    private String name;

    @Column(nullable=false, length=100)
    private String category;

    @Column(columnDefinition="text")
    private String description;

    @Column(name="icon_url", length=255)
    private String iconUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=10)
    private SubjectStatus status = SubjectStatus.ACTIVE;

    @CreationTimestamp
    @Column(name="created_at", updatable=false)
    private Instant createdAt;
}
