package com.example.cyberstudent.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "giaovien")
public class GiaoVien {

    @Id
    @Column(name = "ma_gv", length = 20, nullable = false)
    private String maGv;

    @Column(name = "ten_gv", length = 100)
    private String tenGv;

    @Column(name = "tuoi")
    private int tuoi;

    @Column(name = "ghichu", length = 255)
    private String ghiChu;

    @Column(name = "ngay_vao_lam")
    private LocalDate ngayVaoLam;
}