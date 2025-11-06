package com.edutech.users.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String phone;
    private String gender;       // trả về String

    private LocalDate dateOfBirth;
    private String role;         // trả về String
    private String status;       // trả về String

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
