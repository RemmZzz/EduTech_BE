package com.edutech.auth.service;

import com.edutech.auth.dto.*;
import com.edutech.auth.entity.OtpCode;
import com.edutech.auth.entity.RefreshToken;
import com.edutech.auth.repository.OtpCodeRepository;
import com.edutech.auth.repository.RefreshTokenRepository;
import com.edutech.common.api.StdError;
import com.edutech.common.exception.AppException;
import com.edutech.email.EmailService;
import com.edutech.security.jwt.JwtUtil;
import com.edutech.users.entity.User;
import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import com.edutech.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwt;
    private final OtpCodeRepository otpRepo;
    private final RefreshTokenRepository refreshRepo;
    private final EmailService emailService;
    private final long refreshExpirationMs;
    private final MessageSource ms;

    public AuthServiceImpl(UserRepository userRepo,
                           PasswordEncoder encoder,
                           AuthenticationManager authManager,
                           JwtUtil jwt,
                           OtpCodeRepository otpRepo,
                           RefreshTokenRepository refreshRepo,
                           EmailService emailService,
                           MessageSource ms,
                           @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
        this.otpRepo = otpRepo;
        this.refreshRepo = refreshRepo;
        this.emailService = emailService;
        this.ms = ms;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    /* --------------------------- helpers --------------------------- */

    private String norm(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String msg(String key, Object... args) {
        return ms.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }

    private Role safeRole(String roleFromClient) {
        Role desired = Role.USER;
        if (roleFromClient == null || roleFromClient.isBlank()) return desired;
        try {
            Role parsed = Role.valueOf(roleFromClient.trim().toUpperCase(Locale.ROOT));
            if (parsed == Role.USER || parsed == Role.TUTOR) desired = parsed;
        } catch (IllegalArgumentException ignored) { /* fallback USER */ }
        return desired;
    }

    /* --------------------------- flows --------------------------- */

    @Override
    public void register(RegisterRequest req) {
        final String email = norm(req.getEmail());
        if (userRepo.existsByEmail(email)) {
            throw new AppException(StdError.EMAIL_EXISTS, msg("auth.email_exists"));
        }

        var user = User.builder()
                .email(email)
                .password(encoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .role(safeRole(req.getRole()))
                .status(UserStatus.PENDING)
                .build();

        userRepo.save(user);
        sendOtp(email, "VERIFY");
        // Không throw hay return message ở service; controller sẽ trả ApiResponse.ok với message i18n.
    }

    @Override
    public String login(LoginRequest req) {
        final String email = norm(req.getEmail());

        // xác thực cred (nếu sai sẽ bị GlobalExceptionHandler map thành AUTH/BAD_CREDENTIALS)
        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.getPassword()));

        var u = userRepo.findByEmail(email).orElseThrow(
                () -> new AppException(StdError.NOT_FOUND, msg("common.not_found"))
        );

        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(StdError.ACCOUNT_NOT_VERIFIED, msg("auth.account_not_verified"));
        }

        // payload claim: role
        return jwt.generateToken(u.getEmail(), Map.of("role", u.getRole().name()));
    }

    @Override
    public void sendOtp(String emailRaw, String type) {
        final String email = norm(emailRaw);
        String code = String.valueOf(new SecureRandom().nextInt(900_000) + 100_000);

        otpRepo.save(
                OtpCode.builder()
                        .email(email)
                        .code(code)
                        .type(type)
                        .expiresAt(OffsetDateTime.now().plusMinutes(10))
                        .build()
        );

        // Email đơn giản; có thể chuyển HTML template tuỳ ý
        String subject = "[EduTech] OTP: " + code + " (10 phút)";
        String content = "Mã OTP của bạn: " + code + " (hiệu lực 10 phút). Loại: " + type;
        emailService.send(email, subject, content);
    }

    @Override
    public void verifyOtp(VerifyOtpRequest req) {
        final String email = norm(req.getEmail());

        var otp = otpRepo.findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email, req.getType())
                .orElseThrow(() -> new AppException(StdError.OTP_NOT_FOUND, msg("auth.otp_not_found")));

        if (otp.isUsed() || OffsetDateTime.now().isAfter(otp.getExpiresAt()) || !otp.getCode().equals(req.getCode())) {
            throw new AppException(StdError.OTP_INVALID, msg("auth.otp_invalid"));
        }

        otp.setUsed(true);
        otpRepo.save(otp);

        if ("VERIFY".equalsIgnoreCase(req.getType())) {
            var u = userRepo.findByEmail(email).orElseThrow(
                    () -> new AppException(StdError.NOT_FOUND, msg("common.not_found"))
            );
            u.setStatus(UserStatus.ACTIVE);
            userRepo.save(u);
        }
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest req) {
        final String email = norm(req.getEmail());
        if (!userRepo.existsByEmail(email)) {
            throw new AppException(StdError.NOT_FOUND, msg("common.not_found"));
        }
        sendOtp(email, "RESET");
    }

    @Override
    public void resetPassword(ResetPasswordRequest req) {
        final String email = norm(req.getEmail());

        // xác thực OTP RESET
        var v = new VerifyOtpRequest();
        v.setEmail(email);
        v.setCode(req.getCode());
        v.setType("RESET");
        verifyOtp(v);

        var u = userRepo.findByEmail(email).orElseThrow(
                () -> new AppException(StdError.NOT_FOUND, msg("common.not_found"))
        );
        u.setPassword(encoder.encode(req.getNewPassword()));
        userRepo.save(u);

        // revoke toàn bộ refresh token cũ để tăng an toàn
        refreshRepo.deleteByEmail(email);
    }

    @Override
    public RefreshToken issueRefreshToken(String emailRaw) {
        final String email = norm(emailRaw);

        // chỉ 1 refresh token active / user
        refreshRepo.deleteByEmail(email);

        String token = jwt.generateToken("refresh:" + email, Map.of("type", "refresh"));
        return refreshRepo.save(
                RefreshToken.builder()
                        .email(email)
                        .token(token)
                        .expiresAt(OffsetDateTime.now().plus(Duration.ofMillis(refreshExpirationMs)))
                        .build()
        );
    }

    @Override
    public String refreshAccessToken(String refreshToken) {
        var rt = refreshRepo.findByTokenAndRevokedFalse(refreshToken)
                .orElseThrow(() -> new AppException(StdError.REFRESH_INVALID, msg("auth.refresh_invalid")));

        if (OffsetDateTime.now().isAfter(rt.getExpiresAt())) {
            throw new AppException(StdError.REFRESH_EXPIRED, msg("auth.refresh_expired"));
        }

        String email = jwt.getSubject(refreshToken).replaceFirst("^refresh:", "");
        return jwt.generateToken(email, Map.of());
    }
}
