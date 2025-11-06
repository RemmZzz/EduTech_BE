package com.edutech.users;

import com.edutech.users.dto.UserResponse;
import com.edutech.users.entity.User;

public final class UserMapper {
    private UserMapper() {}

    public static UserResponse toDto(User u) {
        if (u == null) return null;
        return UserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .avatarUrl(u.getAvatarUrl())
                .phone(u.getPhone())
                .gender(u.getGender())
                .dateOfBirth(u.getDateOfBirth())
                .role(u.getRole() == null ? null : u.getRole().name())
                .status(u.getStatus() == null ? null : u.getStatus().name())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
