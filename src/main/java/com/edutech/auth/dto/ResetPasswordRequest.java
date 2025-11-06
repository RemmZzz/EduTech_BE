package com.edutech.auth.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ResetPasswordRequest { @Email @NotBlank private String email; @NotBlank private String code; @NotBlank private String newPassword; }
