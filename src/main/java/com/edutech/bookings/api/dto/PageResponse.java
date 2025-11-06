package com.edutech.bookings.api.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T, U> PageResponse<U> from(Page<T> page, java.util.function.Function<T,U> mapper) {
        return new PageResponse<>(
                page.map(mapper).getContent(),
                page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages()
        );
    }
}
