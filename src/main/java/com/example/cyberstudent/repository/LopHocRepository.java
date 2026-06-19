package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.LopHoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LopHocRepository extends JpaRepository<LopHoc, String>, JpaSpecificationExecutor<LopHoc> {
}
