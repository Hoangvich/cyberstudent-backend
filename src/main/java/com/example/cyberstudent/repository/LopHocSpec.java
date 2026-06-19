package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.LopHoc;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class LopHocSpec {

    public static Specification<LopHoc> filter(String keyword, String maGiangVien, Boolean loaiLop) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("maLop")),  like),
                        cb.like(cb.lower(root.get("tenLop")), like)
                ));
            }

            if (maGiangVien != null && !maGiangVien.isBlank()) {
                predicates.add(cb.equal(root.get("maGiangVien"), maGiangVien.trim()));
            }

            if (loaiLop != null) {
                if (loaiLop) {
                    predicates.add(cb.equal(root.get("loaiLop"), true));
                } else {

                    predicates.add(cb.or(
                            cb.equal(root.get("loaiLop"), false),
                            cb.isNull(root.get("loaiLop"))
                    ));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
