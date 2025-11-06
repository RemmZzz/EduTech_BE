package com.edutech.schedules.service.impl;

import com.edutech.schedules.api.dto.*;
import com.edutech.schedules.domain.Schedule;
import com.edutech.schedules.repository.ScheduleRepository;
import com.edutech.schedules.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {
    private final ScheduleRepository repo;

    private static ScheduleResponse toRes(Schedule s) {
        return new ScheduleResponse(s.getId(), s.getTutorId(), s.getDate(),
                s.getStartTime(), s.getEndTime(), s.getAvailable());
    }

    @Override @Transactional(readOnly = true)
    public Page<ScheduleResponse> list(Long tutorId, boolean includeAll, Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("date").ascending().and(Sort.by("startTime").ascending()));
        }
        return repo.findByTutor(tutorId, includeAll, pageable).map(ScheduleServiceImpl::toRes);
    }

    private void validateTimeRange(ScheduleRequest r) {
        if (!r.endTime().isAfter(r.startTime())) {
            throw new IllegalArgumentException("endTime phải lớn hơn startTime");
        }
    }

    @Override @Transactional
    public Long create(Long tutorId, ScheduleRequest req) {
        validateTimeRange(req);
        boolean overlap = repo.existsOverlap(tutorId, req.date(), req.startTime(), req.endTime(), null);
        if (overlap) throw new IllegalArgumentException("Slot bị trùng thời gian.");
        var s = Schedule.builder()
                .tutorId(tutorId)
                .date(req.date())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .available(true)
                .build();
        return repo.save(s).getId();
    }

    @Override @Transactional
    public void updateAvailability(Long tutorId, Long scheduleId, boolean available) {
        Schedule s = repo.findByIdAndTutorId(scheduleId, tutorId).orElseThrow();
        s.setAvailable(available);
    }

    @Override @Transactional
    public void delete(Long tutorId, Long scheduleId) {
        Schedule s = repo.findByIdAndTutorId(scheduleId, tutorId).orElseThrow();
        repo.delete(s);
    }
}
