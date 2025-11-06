package com.edutech.users.dto;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter
public class UserMeUpdateRequest {
    private String fullName;
    private String phone;
    private String avatarUrl;
    private String gender;       // "MALE"/"FEMALE"/"OTHER"... (String)
    private LocalDate dateOfBirth;
}
