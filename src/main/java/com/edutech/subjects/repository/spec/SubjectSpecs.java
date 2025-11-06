package com.edutech.subjects.repository.spec;

import com.edutech.subjects.domain.*;
import org.springframework.data.jpa.domain.Specification;

public class SubjectSpecs {
    public static Specification<Subject> keyword(String kw) {
        if (kw == null || kw.isBlank()) return null;
        String like = "%" + kw.toLowerCase() + "%";
        return (r,q,cb) -> cb.or(
                cb.like(cb.lower(r.get("name")), like),
                cb.like(cb.lower(r.get("description")), like)
        );
    }
    public static Specification<Subject> category(String cat) {
        if (cat == null || cat.isBlank()) return null;
        return (r,q,cb) -> cb.equal(r.get("category"), cat);
    }
    public static Specification<Subject> status(SubjectStatus st) {
        if (st == null) return null;
        return (r,q,cb) -> cb.equal(r.get("status"), st);
    }
}
