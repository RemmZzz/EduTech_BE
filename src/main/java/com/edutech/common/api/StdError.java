package com.edutech.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StdError implements ErrorCode {
    EMAIL_EXISTS("AUTH/EMAIL_EXISTS", 409),
    ACCOUNT_NOT_VERIFIED("AUTH/ACCOUNT_NOT_VERIFIED", 400),
    OTP_NOT_FOUND("AUTH/OTP_NOT_FOUND", 400),
    OTP_INVALID("AUTH/OTP_INVALID", 400),
    REFRESH_INVALID("AUTH/REFRESH_INVALID", 400),
    REFRESH_EXPIRED("AUTH/REFRESH_EXPIRED", 400),
    BAD_CREDENTIALS("AUTH/BAD_CREDENTIALS", 400),
    VALIDATION_FAILED("COMMON/VALIDATION_FAILED", 400),
    ACCESS_DENIED("COMMON/ACCESS_DENIED", 403),
    NOT_FOUND("COMMON/NOT_FOUND", 404),
    INTERNAL_ERROR("COMMON/INTERNAL_ERROR", 500);

    private final String code;
    private final int http;
    @Override public String code(){ return code; }
    @Override public int httpStatus(){ return http; }
}
