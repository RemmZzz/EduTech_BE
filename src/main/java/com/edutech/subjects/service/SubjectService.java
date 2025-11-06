package com.edutech.subjects.service;

import com.edutech.subjects.api.dto.*;
import org.springframework.data.domain.*;

public interface SubjectService {
    Page<SubjectResponse> search(SubjectSearch req, Pageable pageable, boolean isAdmin);
    SubjectResponse getById(Long id, boolean isAdmin);
    Long create(SubjectRequest req);
    void update(Long id, SubjectRequest req);
    void deactivate(Long id);        // đổi về INACTIVE (soft delete)
    void deleteHard(Long id);        // xóa hẳn (tuỳ chọn)
}
