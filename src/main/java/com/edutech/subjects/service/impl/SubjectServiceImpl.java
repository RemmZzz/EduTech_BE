package com.edutech.subjects.service.impl;

import com.edutech.subjects.api.dto.*;
import com.edutech.subjects.domain.*;
import com.edutech.subjects.repository.SubjectRepository;
import com.edutech.subjects.repository.spec.SubjectSpecs;
import com.edutech.subjects.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {
    private final SubjectRepository repo;

    private static SubjectResponse toRes(Subject s) {
        return new SubjectResponse(s.getId(), s.getName(), s.getCategory(),
                s.getDescription(), s.getIconUrl(), s.getStatus(), s.getCreatedAt());
    }

    @Override @Transactional(readOnly = true)
    public Page<SubjectResponse> search(SubjectSearch r, Pageable p, boolean isAdmin) {
        if (p.getSort().isUnsorted()) {
            p = PageRequest.of(p.getPageNumber(), p.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        Specification<Subject> spec = Specification.allOf(
                SubjectSpecs.keyword(r.keyword()),
                SubjectSpecs.category(r.category()),
                isAdmin ? SubjectSpecs.status(r.status()) : SubjectSpecs.status(SubjectStatus.ACTIVE)
        );
        return repo.findAll(spec, p).map(SubjectServiceImpl::toRes);
    }

    @Override @Transactional(readOnly = true)
    public SubjectResponse getById(Long id, boolean isAdmin) {
        Subject s = isAdmin
                ? repo.findById(id).orElseThrow()
                : repo.findByIdAndStatus(id, SubjectStatus.ACTIVE).orElseThrow();
        return toRes(s);
    }

    @Override @Transactional
    public Long create(SubjectRequest r) {
        if (repo.existsByNameIgnoreCase(r.name())) throw new IllegalArgumentException("Tên môn đã tồn tại");
        Subject s = Subject.builder()
                .name(r.name().trim())
                .category(r.category().trim())
                .description(r.description())
                .iconUrl(r.iconUrl())
                .status(r.status()==null? SubjectStatus.ACTIVE : r.status())
                .build();
        return repo.save(s).getId();
    }

    @Override @Transactional
    public void update(Long id, SubjectRequest r) {
        Subject s = repo.findById(id).orElseThrow();
        if (!s.getName().equalsIgnoreCase(r.name()) && repo.existsByNameIgnoreCase(r.name())) {
            throw new IllegalArgumentException("Tên môn đã tồn tại");
        }
        s.setName(r.name().trim());
        s.setCategory(r.category().trim());
        s.setDescription(r.description());
        s.setIconUrl(r.iconUrl());
        if (r.status()!=null) s.setStatus(r.status());
    }

    @Override @Transactional
    public void deactivate(Long id) {
        Subject s = repo.findById(id).orElseThrow();
        s.setStatus(SubjectStatus.INACTIVE);
    }

    @Override @Transactional
    public void deleteHard(Long id) { repo.deleteById(id); }
}
