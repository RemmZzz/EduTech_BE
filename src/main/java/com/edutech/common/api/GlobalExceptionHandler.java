package com.edutech.common.api;

import com.edutech.common.exception.AppException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource ms;
    public GlobalExceptionHandler(MessageSource ms) { this.ms = ms; }

    private String msg(String key, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        return ms.getMessage(key, args, key, locale);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleApp(AppException ex) {
        var ec = ex.getErrorCode();
        ApiResponse<Void> body = ApiResponse.<Void>fail(ec.code(), ex.getMessage(), null);
        return ResponseEntity.status(ec.httpStatus()).body(body);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCred(BadCredentialsException ex) {
        ApiResponse<Void> body = ApiResponse.<Void>fail(
                StdError.BAD_CREDENTIALS.code(),
                msg("auth.bad_credentials"),
                null
        );
        return ResponseEntity.status(StdError.BAD_CREDENTIALS.httpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String,String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String,String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        f -> f.getField(),
                        f -> f.getDefaultMessage(),
                        (a,b) -> a
                ));
        ApiResponse<Map<String,String>> body = ApiResponse.fail(
                StdError.VALIDATION_FAILED.code(),
                msg("common.validation_failed"),
                errors
        );
        return ResponseEntity.status(StdError.VALIDATION_FAILED.httpStatus()).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Map<String,String>>> handleConstraint(ConstraintViolationException ex) {
        Map<String,String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getMessage(),
                        (a,b) -> a
                ));
        ApiResponse<Map<String,String>> body = ApiResponse.fail(
                StdError.VALIDATION_FAILED.code(),
                msg("common.validation_failed"),
                errors
        );
        return ResponseEntity.status(StdError.VALIDATION_FAILED.httpStatus()).body(body);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleSql(DataIntegrityViolationException ex) {
        ApiResponse<Void> body = ApiResponse.<Void>fail(
                StdError.INTERNAL_ERROR.code(),
                msg("common.db_error"),
                null
        );
        return ResponseEntity.status(StdError.INTERNAL_ERROR.httpStatus()).body(body);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuth(AuthenticationException ex) {
        ApiResponse<Void> body = ApiResponse.<Void>fail(
                StdError.ACCESS_DENIED.code(),
                msg("common.access_denied"),
                null
        );
        return ResponseEntity.status(StdError.ACCESS_DENIED.httpStatus()).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(Exception ex) {
        ApiResponse<Void> body = ApiResponse.<Void>fail(
                StdError.INTERNAL_ERROR.code(),
                msg("common.internal_error"),
                null
        );
        return ResponseEntity.status(StdError.INTERNAL_ERROR.httpStatus()).body(body);
    }
}
