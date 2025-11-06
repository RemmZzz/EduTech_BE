package com.edutech.tutors.api;

import com.edutech.security.AuthFacade;
import com.edutech.tutors.api.dto.*;
import com.edutech.tutors.service.TutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutors")
@RequiredArgsConstructor
public class TutorController {

    private final TutorService service;
    private final AuthFacade auth; // đọc userId/role từ JWT

    @GetMapping("/search")
    public Page<TutorResponse> search(TutorSearchRequest req,
                                      @PageableDefault(size = 12, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(req, pageable, auth.hasRole("ROLE_ADMIN"));
    }

    @GetMapping("/{id}")
    public TutorResponse get(@PathVariable Long id) {
        if (auth.isAuthenticated() && auth.hasRole("ROLE_ADMIN"))
            return service.getByIdForOwnerOrAdmin(id, auth.userId(), true);
        if (auth.isAuthenticated())
            return service.getByIdForOwnerOrAdmin(id, auth.userId(), false);
        return service.getPublicById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TUTOR')")
    public IdResponse create(@RequestBody @jakarta.validation.Valid TutorCreateRequest req) {
        Long id = service.create(req, auth.userId(), auth.hasRole("ROLE_ADMIN"));
        return new IdResponse(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TUTOR')")
    public void update(@PathVariable Long id, @RequestBody @jakarta.validation.Valid TutorUpdateRequest req) {
        service.update(id, req, auth.userId(), auth.hasRole("ROLE_ADMIN"));
    }

    // Duyệt / Ẩn (tương đương approve/hide)
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public void approve(@PathVariable Long id) { service.approve(id); }

    @PostMapping("/{id}/hide")
    @PreAuthorize("hasRole('ADMIN')")
    public void hide(@PathVariable Long id) { service.hide(id); }

    public record IdResponse(Long id) {}
}
