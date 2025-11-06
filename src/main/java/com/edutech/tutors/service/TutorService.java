package com.edutech.tutors.service;

import com.edutech.tutors.api.dto.*;
import org.springframework.data.domain.*;

public interface TutorService {
    Page<TutorResponse> search(TutorSearchRequest req, Pageable pageable, boolean isAdmin);
    TutorResponse getPublicById(Long id);
    TutorResponse getByIdForOwnerOrAdmin(Long id, Long userId, boolean isAdmin);
    Long create(TutorCreateRequest req, Long callerUserId, boolean isAdmin);
    void update(Long id, TutorUpdateRequest req, Long callerUserId, boolean isAdmin);
    void approve(Long id);
    void hide(Long id);
}
