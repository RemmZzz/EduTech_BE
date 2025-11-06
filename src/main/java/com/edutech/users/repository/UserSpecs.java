package com.edutech.users.repository;

import com.edutech.users.entity.User;
import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecs {

    private UserSpecs() {}

    public static Specification<User> keyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;
        String like = "%" + keyword.trim().toLowerCase() + "%";
        return (root, q, cb) -> cb.or(
                cb.like(cb.lower(root.get("fullName")), like),
                cb.like(cb.lower(root.get("email")), like),
                cb.like(cb.lower(root.get("phone")), like)
        );
    }

    public static Specification<User> role(Role role) {
        if (role == null) return null;
        // cột role là VARCHAR(10) -> ánh xạ qua Converter; so sánh theo field enum
        return (root, q, cb) -> cb.equal(root.get("role"), role);
    }

    public static Specification<User> status(UserStatus status) {
        if (status == null) return null;
        return (root, q, cb) -> cb.equal(root.get("status"), status);
    }
}
