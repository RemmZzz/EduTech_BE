package com.edutech.courses.api;

import com.edutech.courses.api.dto.*;
import com.edutech.courses.service.CourseService;
import com.edutech.security.AuthFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;


import java.util.List;

@RestController
@RequestMapping("/courses") // nếu muốn /api/courses thì đổi ở đây
@RequiredArgsConstructor
public class CourseController {

    private final CourseService service;
    private final AuthFacade auth;

    private boolean isAdmin() { return auth.hasRole("ROLE_ADMIN"); }
    private Long uid() {
        Long id = auth.userId();
        if (id == null) throw new IllegalStateException("Không xác định user từ token.");
        return id;
    }

    // ---------- Courses ----------
    @GetMapping
    public Page<CourseResponse> search(CourseSearch req,
                                       @PageableDefault(size=12, sort="createdAt", direction=Sort.Direction.DESC) Pageable pageable) {
        return service.search(req, pageable, isAdmin());
    }

    @GetMapping("/{id}")
    public CourseResponse get(@PathVariable Long id) {
        return service.getById(id, auth.userId(), isAdmin());
    }

    @PostMapping
    public IdRes create(@RequestBody @Valid CourseRequest req) {
        Long id = service.create(req, uid(), isAdmin());
        return new IdRes(id);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @RequestBody @Valid CourseRequest req) {
        service.update(id, req, uid(), isAdmin());
    }

    @PostMapping("/{id}/publish")
    public void publish(@PathVariable Long id) {
        service.publish(id, uid(), isAdmin());
    }

    @PostMapping("/{id}/archive")
    public void archive(@PathVariable Long id) {
        service.archive(id, uid(), isAdmin());
    }

    @DeleteMapping("/{id}")
    public void deleteSoft(@PathVariable Long id) {
        service.archive(id, uid(), isAdmin());
    }

    // ---------- Lessons ----------
    @GetMapping("/{id}/lessons")
    public List<LessonResponse> listLessons(@PathVariable Long id) {
        boolean publicOnly = !isAdmin();
        return service.listLessons(id, publicOnly);
    }

    @PostMapping("/{id}/lessons")
    public IdRes addLesson(@PathVariable Long id, @RequestBody @Valid LessonRequest req) {
        Long lessonId = service.addLesson(id, req, uid(), isAdmin());
        return new IdRes(lessonId);
    }

    @PutMapping("/{id}/lessons/{lessonId}")
    public void updateLesson(@PathVariable Long id, @PathVariable Long lessonId,
                             @RequestBody @Valid LessonRequest req) {
        service.updateLesson(id, lessonId, req, uid(), isAdmin());
    }

    @DeleteMapping("/{id}/lessons/{lessonId}")
    public void deleteLesson(@PathVariable Long id, @PathVariable Long lessonId) {
        service.deleteLesson(id, lessonId, uid(), isAdmin());
    }

    // ---------- Enrollment & Progress ----------
    @PostMapping("/{id}/enroll")
    public void enroll(@PathVariable Long id, @RequestBody(required = false) EnrollRequest ignored) {
        service.enroll(id, uid());
    }

    @PatchMapping("/{id}/progress")
    public void updateProgress(@PathVariable Long id, @RequestBody @Valid ProgressRequest req) {
        service.updateProgress(id, uid(), req.progressPercent());
    }

    public record IdRes(Long id) {}
}
