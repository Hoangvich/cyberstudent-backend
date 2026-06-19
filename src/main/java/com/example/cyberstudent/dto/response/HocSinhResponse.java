package com.example.cyberstudent.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class HocSinhResponse {

    private String maHs;
    private String tenHs;
    private String maLop;
    private String tenLop;
    private String tenGv;
    private java.time.LocalDate ngaySinh;
}