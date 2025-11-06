package com.edutech.auth.controller;

import com.edutech.auth.dto.*;
import com.edutech.auth.entity.RefreshToken;
import com.edutech.auth.service.AuthService;
import com.edutech.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final MessageSource ms;

    public AuthController(AuthService authService, MessageSource ms) {
        this.authService = authService;
        this.ms = ms;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "AUTH/REGISTERED",
                        ms.getMessage("auth.register_success", null, LocaleContextHolder.getLocale()),
                        null
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        String access = authService.login(req);
        RefreshToken rt = authService.issueRefreshToken(req.getEmail());
        var data = new AuthResponse(access, rt.getToken(), "Bearer");
        return ResponseEntity.ok(ApiResponse.ok("AUTH/LOGGED_IN", null, data));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest req) {
        String access = authService.refreshAccessToken(req.getRefreshToken());
        var data = new AuthResponse(access, req.getRefreshToken(), "Bearer");
        return ResponseEntity.ok(ApiResponse.ok("AUTH/REFRESHED", null, data));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        authService.verifyOtp(req);
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "AUTH/OTP_VERIFIED",
                        ms.getMessage("auth.otp_verified", null, LocaleContextHolder.getLocale()),
                        null
                )
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "AUTH/OTP_SENT",
                        ms.getMessage("auth.otp_sent", null, LocaleContextHolder.getLocale()),
                        null
                )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "AUTH/PASSWORD_UPDATED",
                        ms.getMessage("auth.password_updated", null, LocaleContextHolder.getLocale()),
                        null
                )
        );
    }
}
