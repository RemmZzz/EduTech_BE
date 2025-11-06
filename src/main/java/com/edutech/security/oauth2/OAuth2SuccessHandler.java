package com.edutech.security.oauth2;

import com.edutech.security.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final JwtUtil jwtUtil; @Value("${app.oauth2.redirect-success}") private String redirectSuccess;
    public OAuth2SuccessHandler(JwtUtil jwtUtil){ this.jwtUtil=jwtUtil; }
    @Override public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res, Authentication auth) throws IOException {
        OAuth2User p=(OAuth2User)auth.getPrincipal(); String email=p.getAttribute("email");
        String access=jwtUtil.generateToken(email, Map.of("auth","OAUTH2"));
        res.sendRedirect(redirectSuccess + "?token=" + URLEncoder.encode(access, StandardCharsets.UTF_8));
    }
}
