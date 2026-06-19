package com.example.cyberstudent.repository;

import com.example.cyberstudent.dto.response.HocSinhResponse;
import com.example.cyberstudent.entity.HocSinh;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HocSinhRepository extends JpaRepository<HocSinh, String>, JpaSpecificationExecutor<HocSinh> {


    @Query("""
            SELECT new com.example.cyberstudent.dto.response.HocSinhResponse(
                hs.maHs, hs.tenHs, lh.maLop, lh.tenLop, gv.tenGv, hs.ngaySinh
            )
            FROM HocSinh hs
            LEFT JOIN LopHoc lh ON hs.maLop = lh.maLop
            LEFT JOIN GiaoVien gv ON lh.maGiangVien = gv.maGv
            """)
    List<HocSinhResponse> findAllHocSinhWithDetails();


    @Query(value = """
            SELECT hs.ma_lop AS maLop, hs.ten_hs AS tenHs, lh.ten_lop AS tenLop
            FROM hocsinh hs
            INNER JOIN lophoc lh ON hs.ma_lop = lh.ma_lop
            ORDER BY lh.ten_lop ASC, SUBSTRING_INDEX(hs.ten_hs, ' ', -1) ASC, hs.ten_hs ASC
            """, nativeQuery = true)
    List<DSLopProjection> findDSLopOrdered();


    @Query("SELECT hs.maLop, COUNT(hs) FROM HocSinh hs WHERE hs.maLop IN :maLops GROUP BY hs.maLop")
    List<Object[]> countByMaLopIn(@Param("maLops") List<String> maLops);


    long countByMaLop(String maLop);


    interface DSLopProjection {
        String getMaLop();
        String getTenHs();
        String getTenLop();
    }

}
