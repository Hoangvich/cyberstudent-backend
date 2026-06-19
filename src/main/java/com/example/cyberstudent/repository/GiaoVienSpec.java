package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.GiaoVien;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class GiaoVienSpec {

    public static Specification<GiaoVien> filter(String keyword, Integer tuoiMin, Integer tuoiMax) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("maGv")),  like),
                        cb.like(cb.lower(root.get("tenGv")), like)
                ));
            }

            if (tuoiMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("tuoi"), tuoiMin));
            }
            if (tuoiMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("tuoi"), tuoiMax));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
