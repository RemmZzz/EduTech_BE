package com.edutech.auth.service;
import com.edutech.auth.dto.*;
import com.edutech.auth.entity.RefreshToken;

public interface AuthService {
    void register(RegisterRequest req); String login(LoginRequest req);
    void sendOtp(String email, String type); void verifyOtp(VerifyOtpRequest req);
    void forgotPassword(ForgotPasswordRequest req); void resetPassword(ResetPasswordRequest req);
    RefreshToken issueRefreshToken(String email); String refreshAccessToken(String refreshToken);
}
