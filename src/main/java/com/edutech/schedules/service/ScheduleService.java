package com.edutech.schedules.service;

import com.edutech.schedules.api.dto.*;
import org.springframework.data.domain.*;

public interface ScheduleService {
    Page<ScheduleResponse> list(Long tutorId, boolean includeAll, Pageable pageable);
    Long create(Long tutorId, ScheduleRequest req);
    void updateAvailability(Long tutorId, Long scheduleId, boolean available);
    void delete(Long tutorId, Long scheduleId);
}
