package com.edutech.subjects.repository;

import com.edutech.subjects.domain.Subject;
import com.edutech.subjects.domain.SubjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface SubjectRepository
        extends JpaRepository<Subject, Long>, JpaSpecificationExecutor<Subject> {

    boolean existsByNameIgnoreCase(String name);

    // ĐÚNG: id trước, status sau (khớp "findByIdAndStatus")
    Optional<Subject> findByIdAndStatus(Long id, SubjectStatus status);
}
