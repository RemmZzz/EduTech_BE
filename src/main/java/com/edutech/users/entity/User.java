package com.edutech.users.entity;

import com.edutech.users.converter.RoleConverter;
import com.edutech.users.converter.UserStatusConverter;
import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(length = 15)
    private String phone;

    // DB: VARCHAR(10)
    @Column(length = 10)
    private String gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    // DB: VARCHAR(10) qua converter
    @Convert(converter = RoleConverter.class)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private Role role = Role.USER;

    @Convert(converter = UserStatusConverter.class)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private UserStatus status = UserStatus.PENDING;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;
}
