package com.edutech.subjects.api;

import com.edutech.security.AuthFacade;
import com.edutech.subjects.api.dto.*;
import com.edutech.subjects.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService service;
    private final AuthFacade auth;

    // GET /api/subjects?keyword=math&category=Science&status=ACTIVE&page=0&size=12&sort=createdAt,desc
    @GetMapping
    public Page<SubjectResponse> search(SubjectSearch req,
                                        @PageableDefault(size=12, sort="createdAt", direction=Sort.Direction.DESC) Pageable pageable) {
        return service.search(req, pageable, auth.hasRole("ROLE_ADMIN"));
    }

    @GetMapping("/{id}")
    public SubjectResponse get(@PathVariable Long id) {
        return service.getById(id, auth.hasRole("ROLE_ADMIN"));
    }

    @PostMapping
    public IdRes create(@RequestBody @Valid SubjectRequest req) {
        // yêu cầu ADMIN: đã chặn ở SecurityConfig
        return new IdRes(service.create(req));
    }

    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @RequestBody @Valid SubjectRequest req) {
        service.update(id, req);
    }

    // Soft delete -> INACTIVE
    @DeleteMapping("/{id}")
    public void deactivate(@PathVariable Long id,
                           @RequestParam(defaultValue = "false") boolean hard) {
        if (hard && auth.hasRole("ROLE_ADMIN")) service.deleteHard(id);
        else service.deactivate(id);
    }

    public record IdRes(Long id) {}
}
