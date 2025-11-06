package com.edutech.schedules.api;

import com.edutech.schedules.api.dto.*;
import com.edutech.schedules.service.ScheduleService;
import com.edutech.security.AuthFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tutors/{tutorId}/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService service;
    private final AuthFacade auth;

    private boolean isAdmin() { return auth.hasRole("ROLE_ADMIN"); }
    private boolean isOwner(Long tutorId) {
        Long uid = auth.userId();
        return uid != null && uid.equals(tutorId);
    }
    private void requireOwnerOrAdmin(Long tutorId) {
        if (!(isAdmin() || isOwner(tutorId))) {
            throw new IllegalStateException("Bạn không có quyền thao tác lịch dạy của tutor này.");
        }
    }

    // List: public thấy available=true; owner/admin thấy tất cả
    @GetMapping
    public Page<ScheduleResponse> list(@PathVariable Long tutorId,
                                       @PageableDefault(size=20, sort={"date","startTime"}) Pageable pageable) {
        boolean includeAll = isAdmin() || isOwner(tutorId);
        return service.list(tutorId, includeAll, pageable);
    }

    // Create slot
    @PostMapping
    public IdRes create(@PathVariable Long tutorId, @RequestBody @Valid ScheduleRequest req) {
        requireOwnerOrAdmin(tutorId);
        return new IdRes(service.create(tutorId, req));
    }

    // Update availability
    @PatchMapping("/{scheduleId}")
    public void update(@PathVariable Long tutorId, @PathVariable Long scheduleId,
                       @RequestBody @Valid ScheduleAvailabilityRequest req) {
        requireOwnerOrAdmin(tutorId);
        service.updateAvailability(tutorId, scheduleId, req.available());
    }

    // Delete slot
    @DeleteMapping("/{scheduleId}")
    public void delete(@PathVariable Long tutorId, @PathVariable Long scheduleId) {
        requireOwnerOrAdmin(tutorId);
        service.delete(tutorId, scheduleId);
    }

    public record IdRes(Long id) {}
}
