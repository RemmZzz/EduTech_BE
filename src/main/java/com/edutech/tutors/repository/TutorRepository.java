package com.edutech.tutors.repository;

import com.edutech.tutors.domain.Tutor;
import org.springframework.data.jpa.repository.*;

import java.util.Optional;

public interface TutorRepository extends JpaRepository<Tutor, Long>, JpaSpecificationExecutor<Tutor> {
    Optional<Tutor> findByIdAndApprovedTrue(Long id);
    Optional<Tutor> findByIdAndUserId(Long id, Long userId);
}
