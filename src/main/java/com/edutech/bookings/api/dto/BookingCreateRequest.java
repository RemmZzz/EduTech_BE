package com.edutech.bookings.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record BookingCreateRequest(
        @NotNull Long studentId,
        @NotNull Long scheduleId,
        @NotNull @Positive BigDecimal price,
        String note
) {}
