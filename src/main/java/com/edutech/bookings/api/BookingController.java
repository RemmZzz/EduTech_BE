package com.edutech.bookings.api;

import com.edutech.bookings.api.dto.*;
import com.edutech.bookings.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;

    @PostMapping
    public BookingResponse create(@Valid @RequestBody BookingCreateRequest req) {
        return service.create(req);
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public PageResponse<BookingResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        var page = service.list(pageable);
        return PageResponse.from(page, it -> it); // đã là BookingResponse
    }

    @PostMapping("/{id}/confirm")
    public BookingResponse confirm(@PathVariable Long id) { return service.confirm(id); }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) { return service.cancel(id); }

    @PostMapping("/{id}/complete")
    public BookingResponse complete(@PathVariable Long id) { return service.complete(id); }

    // endpoint nội bộ cho module payments
    @PostMapping("/internal/{id}/mark-paid")
    public void markPaid(@PathVariable Long id) { service.markPaid(id); }
}
