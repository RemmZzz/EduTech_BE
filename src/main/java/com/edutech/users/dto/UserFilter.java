package com.edutech.users.dto;

import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import lombok.Data;

@Data
public class UserFilter {
    private Integer page;
    private Integer size;
    private String  sort;      // ví dụ: "createdAt,asc"
    private String  keyword;   // tìm theo tên/email/phone

    // DÙNG ENUM thay vì String
    private Role role;         // USER / TUTOR / ADMIN ...
    private UserStatus status; // ACTIVE / INACTIVE / PENDING / BANNED
}
