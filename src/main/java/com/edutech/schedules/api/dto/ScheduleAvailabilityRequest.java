package com.edutech.schedules.api.dto;

import jakarta.validation.constraints.NotNull;

public record ScheduleAvailabilityRequest(@NotNull Boolean available) {}
