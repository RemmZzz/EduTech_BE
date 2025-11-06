package com.edutech.tutors.service.impl;

import com.edutech.tutors.api.dto.*;
import com.edutech.tutors.domain.Tutor;
import com.edutech.tutors.repository.TutorRepository;
import com.edutech.tutors.repository.spec.TutorSpecs;
import com.edutech.tutors.service.TutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TutorServiceImpl implements TutorService {
    private final TutorRepository repo;

    private TutorResponse toRes(Tutor t) {
        return new TutorResponse(
                t.getId(), t.getUserId(), t.getBio(), t.getExperienceYears(),
                t.getDegree(), t.getHourlyRate(), t.getAddress(),
                t.getTeachingMode(), t.getApproved(), t.getCreatedAt(), t.getUpdatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TutorResponse> search(TutorSearchRequest r, Pageable p, boolean isAdmin) {
        // Nếu không truyền sort -> mặc định sort theo updatedAt desc
        if (p.getSort().isUnsorted()) {
            p = PageRequest.of(p.getPageNumber(), p.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "updatedAt"));
        }

        Specification<Tutor> spec = Specification.allOf(
                TutorSpecs.keyword(r.keyword()),
                TutorSpecs.yearsBetween(r.minYears(), r.maxYears()),
                TutorSpecs.rateBetween(r.minRate(), r.maxRate()),
                TutorSpecs.mode(r.teachingMode()),
                isAdmin ? TutorSpecs.approved(r.approved()) : TutorSpecs.approved(true)
        );

        return repo.findAll(spec, p).map(this::toRes);
    }

    @Override
    @Transactional(readOnly = true)
    public TutorResponse getPublicById(Long id) {
        Tutor t = repo.findByIdAndApprovedTrue(id).orElseThrow();
        return toRes(t);
    }

    @Override
    @Transactional(readOnly = true)
    public TutorResponse getByIdForOwnerOrAdmin(Long id, Long userId, boolean isAdmin) {
        Tutor t = isAdmin ? repo.findById(id).orElseThrow()
                : repo.findByIdAndUserId(id, userId).orElseThrow();
        return toRes(t);
    }

    @Override
    @Transactional
    public Long create(TutorCreateRequest r, Long callerUserId, boolean isAdmin) {
        Long owner = (isAdmin && r.userId() != null) ? r.userId() : callerUserId;
        Tutor t = Tutor.builder()
                .userId(owner)
                .bio(r.bio())
                .experienceYears(r.experienceYears())
                .degree(r.degree())
                .hourlyRate(r.hourlyRate())
                .address(r.address())
                .teachingMode(r.teachingMode())
                .approved(false)
                .build();
        return repo.save(t).getId();
    }

    @Override
    @Transactional
    public void update(Long id, TutorUpdateRequest r, Long callerUserId, boolean isAdmin) {
        Tutor t = isAdmin ? repo.findById(id).orElseThrow()
                : repo.findByIdAndUserId(id, callerUserId).orElseThrow();

        if (r.bio() != null) t.setBio(r.bio());
        if (r.experienceYears() != null) t.setExperienceYears(r.experienceYears());
        if (r.degree() != null) t.setDegree(r.degree());
        if (r.hourlyRate() != null) t.setHourlyRate(r.hourlyRate());
        if (r.address() != null) t.setAddress(r.address());
        if (r.teachingMode() != null) t.setTeachingMode(r.teachingMode());

        // Owner sửa -> cần duyệt lại (tuỳ policy)
        if (!isAdmin) t.setApproved(false);
    }

    @Override
    @Transactional
    public void approve(Long id) {
        Tutor t = repo.findById(id).orElseThrow();
        t.setApproved(true);
    }

    @Override
    @Transactional
    public void hide(Long id) {
        Tutor t = repo.findById(id).orElseThrow();
        t.setApproved(false);
    }
}
