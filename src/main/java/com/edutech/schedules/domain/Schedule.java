package com.edutech.schedules.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "schedules",
        indexes = {
                @Index(name="idx_sched_tutor_date", columnList="tutor_id,date"),
                @Index(name="idx_sched_available", columnList="available")
        })
public class Schedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="tutor_id", nullable = false)
    private Long tutorId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name="start_time", nullable = false)
    private LocalTime startTime;

    @Column(name="end_time", nullable = false)
    private LocalTime endTime;

    @Column(nullable = false)
    private Boolean available = true;
}
