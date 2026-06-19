package com.example.cyberstudent.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "lophoc")
public class LopHoc {

    @Id
    @Column(name = "ma_lop", length = 20, nullable = false)
    private String maLop;

    @Column(name = "ten_lop", length = 100)
    private String tenLop;

    @Column(name = "ma_giangvien", length = 20)
    private String maGiangVien;

    @Column(name = "so_hoc_sinh")
    private Integer soHocSinh;

    @Column(name = "loai_lop")
    private Boolean loaiLop;

    @Column(name = "ghichu", length = 255)
    private String ghiChu;


    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "anh_lop", columnDefinition = "LONGBLOB")
    private byte[] anhLop;

    @Column(name = "anh_content_type", length = 50)
    private String anhContentType;
}
