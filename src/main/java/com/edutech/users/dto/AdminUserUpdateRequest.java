package com.edutech.users.dto;

import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import lombok.*;

@Getter @Setter
public class AdminUserUpdateRequest {
    private String fullName;
    private String phone;
    private String avatarUrl;
    private String gender;       // String
    private Role role;           // enum
    private UserStatus status;   // enum
}
