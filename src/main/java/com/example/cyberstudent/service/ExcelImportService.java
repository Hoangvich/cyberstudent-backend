package com.example.cyberstudent.service;

import com.example.cyberstudent.dto.request.GiaoVienRequest;
import com.example.cyberstudent.dto.request.HocSinhRequest;
import com.example.cyberstudent.dto.request.LopHocRequest;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ExcelImportService {

    private final HocSinhService hocSinhService;
    private final GiaoVienService giaoVienService;
    private final LopHocService lopHocService;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DataFormatter dataFormatter = new DataFormatter(Locale.US);

    public void validateHeaders(File file, java.util.List<String> expectedHeaders) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("File Excel không có dòng tiêu đề.");
            }
            
            for (int i = 0; i < expectedHeaders.size(); i++) {
                String expected = expectedHeaders.get(i);
                String actual = getCellValue(headerRow.getCell(i));
                if (!expected.equalsIgnoreCase(actual)) {
                    throw new IllegalArgumentException("Sai định dạng cột. Cột số " + (i + 1) + " phải là '" + expected + "', nhưng lại là '" + actual + "'.");
                }
            }
        }
    }

    public int importHocSinh(File file) throws IOException {
        int imported = 0;
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String maHs = getCellValue(row.getCell(0));
                String tenHs = getCellValue(row.getCell(1));
                String ngaySinhStr = getCellValue(row.getCell(2));
                String maLop = getCellValue(row.getCell(3));
                String ghiChu = getCellValue(row.getCell(4));

                if (maHs.isBlank() || tenHs.isBlank()) {
                    continue;
                }

                HocSinhRequest request = new HocSinhRequest();
                request.setMaHs(maHs);
                request.setTenHs(tenHs);
                request.setNgaySinh(parseDate(row.getCell(2), ngaySinhStr));
                request.setMaLop(maLop.isBlank() ? null : maLop);
                request.setGhiChu(ghiChu.isBlank() ? null : ghiChu);

                try {
                    hocSinhService.create(request);
                    imported++;
                } catch (Exception ignored) {
                    // Skip invalid or duplicate rows so one bad row does not kill the whole import.
                }
            }
        } finally {
            file.delete();
        }
        return imported;
    }

    public int importGiaoVien(File file) throws IOException {
        int imported = 0;
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String maGv = getCellValue(row.getCell(0));
                String tenGv = getCellValue(row.getCell(1));
                String tuoiStr = getCellValue(row.getCell(2));

                if (maGv.isBlank() || tenGv.isBlank()) {
                    continue;
                }

                GiaoVienRequest request = new GiaoVienRequest();
                request.setMaGv(maGv);
                request.setTenGv(tenGv);
                request.setTuoi(parseInteger(tuoiStr, 30));

                try {
                    giaoVienService.create(request);
                    imported++;
                } catch (Exception ignored) {
                    // Skip invalid or duplicate rows so one bad row does not kill the whole import.
                }
            }
        } finally {
            file.delete();
        }
        return imported;
    }

    public int importLopHoc(File file) throws IOException {
        int imported = 0;
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String maLop = getCellValue(row.getCell(0));
                String tenLop = getCellValue(row.getCell(1));
                String maGiangVien = getCellValue(row.getCell(2));
                String soHocSinhStr = getCellValue(row.getCell(3));

                if (maLop.isBlank() || tenLop.isBlank()) {
                    continue;
                }

                LopHocRequest request = new LopHocRequest();
                request.setMaLop(maLop);
                request.setTenLop(tenLop);
                request.setMaGiangVien(maGiangVien.isBlank() ? null : maGiangVien);
                request.setSoHocSinh(parseInteger(soHocSinhStr, 0));

                try {
                    lopHocService.create(request);
                    imported++;
                } catch (Exception ignored) {
                    // Skip invalid or duplicate rows so one bad row does not kill the whole import.
                }
            }
        } finally {
            file.delete();
        }
        return imported;
    }

    private LocalDate parseDate(Cell cell, String rawValue) {
        if (cell != null && cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC
                && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(rawValue.trim(), dateFormatter);
        } catch (Exception ignored) {
            return null;
        }
    }

    private int parseInteger(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return (int) Double.parseDouble(value.trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate().format(dateFormatter);
        }
        return dataFormatter.formatCellValue(cell).trim();
    }
}
