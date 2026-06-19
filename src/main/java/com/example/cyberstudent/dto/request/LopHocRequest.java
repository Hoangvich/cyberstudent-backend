package com.example.cyberstudent.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LopHocRequest {

    @NotBlank(message = "Mã lớp không được để trống")
    @Size(max = 20, message = "Mã lớp tối đa 20 ký tự")
    private String maLop;

    @NotBlank(message = "Tên lớp không được để trống")
    @Size(max = 100, message = "Tên lớp tối đa 100 ký tự")
    private String tenLop;

    @Size(max = 20, message = "Mã giáo viên tối đa 20 ký tự")
    private String maGiangVien;

    @NotNull(message = "Số học sinh không được để trống")
    @Min(value = 0,   message = "Số học sinh không được âm")
    @Max(value = 200, message = "Số học sinh tối đa 200")
    private Integer soHocSinh;

    private Boolean loaiLop;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String ghiChu;
}
