package com.edutech.students.api;

import com.edutech.security.AuthFacade;
import com.edutech.students.api.dto.*;
import com.edutech.students.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentMeController {

    private final StudentService service;
    private final AuthFacade auth;

    @GetMapping("/me")
    public StudentMeResponse me() {
        Long uid = requireUserId();
        return service.getMe(uid);
    }

    @PutMapping("/me")
    public StudentMeResponse update(@RequestBody @Valid StudentMeUpdateRequest req) {
        Long uid = requireUserId();
        return service.updateMe(uid, req);
    }

    private Long requireUserId() {
        Long uid = auth.userId();
        if (uid == null) throw new IllegalStateException("Không xác định user từ token.");
        return uid;
    }
}