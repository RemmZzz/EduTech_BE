package com.edutech.users.controller;

import com.edutech.users.dto.*;
import com.edutech.users.enums.Role;
import com.edutech.users.enums.UserStatus;
import com.edutech.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ----- Profile hiện tại -----
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(userService.getMe());
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UserMeUpdateRequest req) {
        return ResponseEntity.ok(userService.updateMe(req));
    }

    // ----- Quản trị người dùng -----
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,    // client gửi "USER|TUTOR|ADMIN"
            @RequestParam(required = false) String status,  // client gửi "ACTIVE|INACTIVE|BANNED|PENDING"
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort
    ) {
        UserFilter f = new UserFilter();
        f.setKeyword(keyword);
        f.setRole(parseRole(role));          // <-- đổi từ String -> enum Role
        f.setStatus(parseStatus(status));    // <-- đổi từ String -> enum UserStatus
        f.setPage(page);
        f.setSize(size);
        f.setSort(sort);
        return ResponseEntity.ok(userService.search(f));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> adminUpdate(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserUpdateRequest req
    ) {
        return ResponseEntity.ok(userService.adminUpdate(id, req));
    }

    // ================= helpers =================
    private Role parseRole(String role) {
        if (role == null || role.isBlank()) return null;
        try { return Role.valueOf(role.trim().toUpperCase()); }
        catch (Exception ignored) { return null; } // bỏ qua nếu client gửi sai
    }

    private UserStatus parseStatus(String status) {
        if (status == null || status.isBlank()) return null;
        try { return UserStatus.valueOf(status.trim().toUpperCase()); }
        catch (Exception ignored) { return null; }
    }
}
