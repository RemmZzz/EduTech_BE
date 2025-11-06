package com.edutech.schedules.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleResponse(
        Long id, Long tutorId, LocalDate date,
        LocalTime startTime, LocalTime endTime, Boolean available
) {}
