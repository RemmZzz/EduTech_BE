package com.edutech.common.exception;

import com.edutech.common.api.ErrorCode;
import lombok.Getter;

@Getter
public class AppException extends RuntimeException {
    private final ErrorCode errorCode;

    public AppException(ErrorCode code, String message) {
        super(message);
        this.errorCode = code;
    }
    public AppException(ErrorCode code) {
        super(code.code());
        this.errorCode = code;
    }
}
