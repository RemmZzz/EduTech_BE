package com.edutech.courses.repository.spec;

import com.edutech.courses.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class CourseSpecs {

    public static Specification<Course> keyword(String kw) {
        if (kw == null || kw.isBlank()) return null;
        String like = "%" + kw.toLowerCase() + "%";
        return (r,q,cb) -> cb.or(
                cb.like(cb.lower(r.get("title")), like),
                cb.like(cb.lower(r.get("description")), like)
        );
    }

    public static Specification<Course> subject(Long subjectId) {
        if (subjectId == null) return null;
        return (r,q,cb) -> cb.equal(r.get("subjectId"), subjectId);
    }

    public static Specification<Course> tutor(Long tutorId) {
        if (tutorId == null) return null;
        return (r,q,cb) -> cb.equal(r.get("tutorId"), tutorId);
    }

    public static Specification<Course> level(CourseLevel level) {
        if (level == null) return null;
        return (r,q,cb) -> cb.equal(r.get("level"), level);
    }

    public static Specification<Course> status(CourseStatus st) {
        if (st == null) return null;
        return (r,q,cb) -> cb.equal(r.get("status"), st);
    }

    public static Specification<Course> priceBetween(BigDecimal min, BigDecimal max) {
        if (min == null && max == null) return null;
        return (r,q,cb) -> {
            if (min != null && max != null) return cb.between(r.get("price"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(r.get("price"), min);
            return cb.lessThanOrEqualTo(r.get("price"), max);
        };
    }
}
