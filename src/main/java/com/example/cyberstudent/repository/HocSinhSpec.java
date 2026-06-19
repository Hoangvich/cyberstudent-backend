package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.HocSinh;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class HocSinhSpec {

    public static Specification<HocSinh> filter(String keyword, String maLop) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("maHs")),  like),
                        cb.like(cb.lower(root.get("tenHs")), like)
                ));
            }

            if (maLop != null && !maLop.isBlank()) {
                predicates.add(cb.equal(root.get("maLop"), maLop.trim()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
