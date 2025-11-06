package com.edutech.bookings.service;

import com.edutech.bookings.api.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingService {
    BookingResponse create(BookingCreateRequest req);
    BookingResponse get(Long id);
    Page<BookingResponse> list(Pageable pageable);
    BookingResponse confirm(Long id);
    BookingResponse cancel(Long id);
    BookingResponse complete(Long id);
    void markPaid(Long id); // để Payments gọi nội bộ
}
