package com.edutech.auth.dto;

import lombok.*;

@Data
@AllArgsConstructor
public class AuthResponse { private String accessToken; private String refreshToken; private String tokenType="Bearer"; }
