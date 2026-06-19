package com.example.cyberstudent.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class HocSinhRequest {

    @NotBlank(message = "Mã học sinh không được để trống")
    @Size(max = 20, message = "Mã học sinh tối đa 20 ký tự")
    private String maHs;

    @NotBlank(message = "Tên học sinh không được để trống")
    @Size(max = 100, message = "Tên học sinh tối đa 100 ký tự")
    private String tenHs;

    @Size(max = 20, message = "Mã lớp tối đa 20 ký tự")
    private String maLop;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String ghiChu;

    private java.time.LocalDate ngaySinh;
}
