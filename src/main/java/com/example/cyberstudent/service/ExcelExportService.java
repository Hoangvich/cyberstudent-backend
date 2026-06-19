package com.example.cyberstudent.service;

import com.example.cyberstudent.dto.response.DSLop;
import com.example.cyberstudent.dto.response.GiaoVienResponse;
import com.example.cyberstudent.dto.response.HocSinhResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelExportService {

    private final HocSinhService hocSinhService;
    private final GiaoVienService giaoVienService;

    public void exportReportHocSinhChiTiet(HttpServletResponse response, String keyword) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"bao_cao_hoc_sinh_chi_tiet.xlsx\"");


        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("Báo cáo Học sinh");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Mã Học Sinh");
            headerRow.createCell(1).setCellValue("Tên Học Sinh");
            headerRow.createCell(2).setCellValue("Mã Lớp");
            headerRow.createCell(3).setCellValue("Tên Lớp");
            headerRow.createCell(4).setCellValue("Giáo Viên Chủ Nhiệm");

            List<HocSinhResponse> data = hocSinhService.getAllHocSinhWithDetails(keyword, 0, Integer.MAX_VALUE).getContent();

            int currentRow = 1;
            for (HocSinhResponse hs : data) {
                Row row = sheet.createRow(currentRow++);
                row.createCell(0).setCellValue(hs.getMaHs());
                row.createCell(1).setCellValue(hs.getTenHs());
                row.createCell(2).setCellValue(hs.getMaLop() != null ? hs.getMaLop() : "");
                row.createCell(3).setCellValue(hs.getTenLop() != null ? hs.getTenLop() : "Chưa xếp lớp");
                row.createCell(4).setCellValue(hs.getTenGv() != null ? hs.getTenGv() : "");
            }

            workbook.write(response.getOutputStream());
            workbook.dispose();
        }
    }

    public void exportReportDsLop(HttpServletResponse response, String maLop) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"bao_cao_ds_lop.xlsx\"");

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("Danh sách theo lớp");
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Mã Lớp");
            headerRow.createCell(1).setCellValue("Tên Lớp");
            headerRow.createCell(2).setCellValue("Tên Học Sinh");

            List<DSLop> data = hocSinhService.getDSLop(maLop, 0, Integer.MAX_VALUE).getContent();

            int currentRow = 1;
            for (DSLop item : data) {
                Row row = sheet.createRow(currentRow++);
                row.createCell(0).setCellValue(item.getMaLop() != null ? item.getMaLop() : "");
                row.createCell(1).setCellValue(item.getTenLop() != null ? item.getTenLop() : "");
                row.createCell(2).setCellValue(item.getTenHs() != null ? item.getTenHs() : "");
            }
            workbook.write(response.getOutputStream());
            workbook.dispose();
        }
    }


    public void exportReportGv2Lop(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"bao_cao_gv_2_lop.xlsx\"");

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("GV 2 lớp");
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Tên Giáo Viên");
            headerRow.createCell(1).setCellValue("Số Lớp Giảng Dạy");

            List<GiaoVienResponse> data = giaoVienService.getGiaoVienCoTu2LopTroLen();

            int currentRow = 1;
            for (GiaoVienResponse item : data) {
                Row row = sheet.createRow(currentRow++);
                row.createCell(0).setCellValue(item.getTenGv() != null ? item.getTenGv() : "");
                row.createCell(1).setCellValue(item.getSoLopHoc() != null ? String.valueOf(item.getSoLopHoc()) : "0");
            }
            workbook.write(response.getOutputStream());
            workbook.dispose();
        }
    }
}
