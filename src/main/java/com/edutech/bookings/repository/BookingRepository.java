package com.edutech.bookings.repository;

import com.edutech.bookings.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByStudentIdAndScheduleId(Long studentId, Long scheduleId);
}
