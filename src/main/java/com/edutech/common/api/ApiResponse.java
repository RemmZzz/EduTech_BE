package com.edutech.common.api;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.Map;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String code;              // mã lỗi/thành công nội bộ (vd: AUTH/OTP_VERIFIED)
    private String message;           // thông điệp hiển thị
    private T data;                   // payload
    private Map<String, Object> meta; // optional (paging, requestId,...)
    private OffsetDateTime timestamp;

    public static <T> ApiResponse<T> ok(String code, String message, T data) {
        return ApiResponse.<T>builder()
                .success(true).code(code).message(message).data(data)
                .timestamp(OffsetDateTime.now()).build();
    }
    public static <T> ApiResponse<T> fail(String code, String message, T data) {
        return ApiResponse.<T>builder()
                .success(false).code(code).message(message).data(data)
                .timestamp(OffsetDateTime.now()).build();
    }
}
