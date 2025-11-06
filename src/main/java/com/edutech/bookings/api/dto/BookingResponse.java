package com.edutech.bookings.api.dto;

import com.edutech.bookings.domain.Booking;
import com.edutech.bookings.domain.enums.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long studentId,
        Long scheduleId,
        BookingStatus status,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        BigDecimal price,
        String currency,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(), b.getStudentId(), b.getScheduleId(),
                b.getStatus(), b.getPaymentStatus(), b.getPaymentMethod(),
                b.getPriceDecimal(), b.getCurrency(), b.getNote(),
                b.getCreatedAt(), b.getUpdatedAt()
        );
    }
}
