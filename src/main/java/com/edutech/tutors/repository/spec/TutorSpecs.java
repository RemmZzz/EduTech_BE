package com.edutech.tutors.repository.spec;

import com.edutech.tutors.domain.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TutorSpecs {

    public static Specification<Tutor> keyword(String kw) {
        if (kw == null || kw.isBlank()) return null;
        String like = "%" + kw.toLowerCase() + "%";
        return (root, q, cb) -> cb.or(
                cb.like(cb.lower(root.get("bio")), like),
                cb.like(cb.lower(root.get("degree")), like),
                cb.like(cb.lower(root.get("address")), like)
        );
    }

    public static Specification<Tutor> yearsBetween(Integer min, Integer max) {
        return (root, q, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (min != null) ps.add(cb.ge(root.get("experienceYears"), min));
            if (max != null) ps.add(cb.le(root.get("experienceYears"), max));
            return ps.isEmpty() ? null : cb.and(ps.toArray(new Predicate[0]));
        };
    }

    public static Specification<Tutor> rateBetween(BigDecimal min, BigDecimal max) {
        return (root, q, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (min != null) ps.add(cb.ge(root.get("hourlyRate"), min));
            if (max != null) ps.add(cb.le(root.get("hourlyRate"), max));
            return ps.isEmpty() ? null : cb.and(ps.toArray(new Predicate[0]));
        };
    }

    public static Specification<Tutor> mode(TeachingMode m) {
        if (m == null) return null;
        return (r,q,cb) -> cb.equal(r.get("teachingMode"), m);
    }

    public static Specification<Tutor> approved(Boolean approved) {
        if (approved == null) return null;
        return (r,q,cb) -> cb.equal(r.get("approved"), approved);
    }
}
