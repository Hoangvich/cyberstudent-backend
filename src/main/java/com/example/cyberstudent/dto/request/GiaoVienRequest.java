package com.example.cyberstudent.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;


@Getter
@Setter
public class GiaoVienRequest {

    @NotBlank(message = "Mã giáo viên không được để trống")
    @Size(max = 20, message = "Mã giáo viên tối đa 20 ký tự")
    private String maGv;

    @NotBlank(message = "Tên giáo viên không được để trống")
    @Size(max = 100, message = "Tên giáo viên tối đa 100 ký tự")
    private String tenGv;

    @NotNull(message = "Tuổi giáo viên không được để trống")
    @Min(value = 18, message = "Tuổi giáo viên tối thiểu 18")
    @Max(value = 70, message = "Tuổi giáo viên tối đa 70")
    private Integer tuoi;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String ghiChu;

    @PastOrPresent(message = "Ngày vào làm không được là ngày trong tương lai")
    private LocalDate ngayVaoLam;
}
