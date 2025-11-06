package com.edutech.common.api;

public interface ErrorCode {
    String code();
    int httpStatus();        // 400, 401, 403, 404, 409, 500...
}
