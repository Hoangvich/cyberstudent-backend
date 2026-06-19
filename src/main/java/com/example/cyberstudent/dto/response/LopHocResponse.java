package com.example.cyberstudent.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class LopHocResponse {

    private String  maLop;
    private String  tenLop;
    private String  maGiangVien;
    private int     soHocSinh;
    private Boolean loaiLop;
    private String  ghiChu;
    private boolean hasAnh;
    private int     soHocSinhHienTai;
}
