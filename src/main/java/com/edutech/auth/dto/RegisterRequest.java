package com.edutech.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @Email @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String fullName;

    // USER | TUTOR (không cho ADMIN). Có thể bỏ trống -> USER
    private String role;
}
