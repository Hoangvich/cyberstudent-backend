package com.example.cyberstudent.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "hocsinh")
public class HocSinh {

    @Id
    @Column(name = "ma_hs", length = 20, nullable = false)
    private String maHs;

    @Column(name = "ten_hs", length = 100)
    private String tenHs;

    @Column(name = "ma_lop", length = 20)
    private String maLop;

    @Column(name = "ghichu", length = 255)
    private String ghiChu;

    @Column(name = "ngay_sinh")
    private java.time.LocalDate ngaySinh;
}
