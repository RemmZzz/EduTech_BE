package com.edutech.courses.repository;

import com.edutech.courses.domain.*;
import org.springframework.data.jpa.repository.*;

import java.util.Optional;

public interface CourseRepository
        extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {

    Optional<Course> findByIdAndStatus(Long id, CourseStatus status);
}
