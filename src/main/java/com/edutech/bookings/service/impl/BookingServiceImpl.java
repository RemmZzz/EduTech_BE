package com.edutech.bookings.service.impl;

import com.edutech.bookings.api.dto.*;
import com.edutech.bookings.domain.Booking;
import com.edutech.bookings.domain.enums.*;
import com.edutech.bookings.repository.BookingRepository;
import com.edutech.bookings.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repo;

    @Override @Transactional
    public BookingResponse create(BookingCreateRequest req) {
        repo.findByStudentIdAndScheduleId(req.studentId(), req.scheduleId())
                .ifPresent(b -> { throw new IllegalStateException("Đã tồn tại booking cho lịch này."); });

        Booking b = new Booking();
        b.setStudentId(req.studentId());
        b.setScheduleId(req.scheduleId());
        b.setPriceDecimal(req.price());
        b.setStatus(BookingStatus.PENDING);
        b.setPaymentStatus(PaymentStatus.UNPAID);
        b.setPaymentMethod(PaymentMethod.SEPAY);
        b.setNote(req.note());

        return BookingResponse.from(repo.save(b));
    }

    @Override @Transactional(readOnly = true)
    public BookingResponse get(Long id) { return BookingResponse.from(find(id)); }

    @Override @Transactional(readOnly = true)
    public Page<BookingResponse> list(Pageable pageable) {
        return repo.findAll(pageable).map(BookingResponse::from);
    }

    @Override @Transactional
    public BookingResponse confirm(Long id) {
        Booking b = find(id);
        if (b.getStatus() == BookingStatus.CANCELLED)
            throw new IllegalStateException("Đã hủy, không thể xác nhận.");
        b.setStatus(BookingStatus.CONFIRMED);
        return BookingResponse.from(b);
    }

    @Override @Transactional
    public BookingResponse cancel(Long id) {
        Booking b = find(id);
        if (b.getStatus() == BookingStatus.COMPLETED)
            throw new IllegalStateException("Đã hoàn tất, không thể hủy.");
        b.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(b);
    }

    @Override @Transactional
    public BookingResponse complete(Long id) {
        Booking b = find(id);
        if (b.getStatus() != BookingStatus.CONFIRMED)
            throw new IllegalStateException("Chỉ hoàn tất khi đã CONFIRMED.");
        b.setStatus(BookingStatus.COMPLETED);
        return BookingResponse.from(b);
    }

    @Override @Transactional
    public void markPaid(Long id) {
        Booking b = find(id);
        b.setPaymentStatus(PaymentStatus.PAID);
    }

    private Booking find(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Booking không tồn tại"));
    }
}
