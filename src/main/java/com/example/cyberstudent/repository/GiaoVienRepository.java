package com.example.cyberstudent.repository;

import com.example.cyberstudent.dto.response.GiaoVienResponse;
import com.example.cyberstudent.entity.GiaoVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GiaoVienRepository extends JpaRepository<GiaoVien, String>, JpaSpecificationExecutor<GiaoVien> {


    @Query("""
         SELECT new com.example.cyberstudent.dto.response.GiaoVienResponse(
             gv.tenGv, COUNT(lh.maLop)
         )
         FROM GiaoVien gv
         JOIN LopHoc lh ON gv.maGv = lh.maGiangVien
         GROUP BY gv.tenGv
         HAVING COUNT(lh.maLop) >= 2
         """)
    List<GiaoVienResponse> findGiaoVienCoTu2LopTroLen();
}
