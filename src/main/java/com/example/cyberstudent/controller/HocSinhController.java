package com.example.cyberstudent.controller;

import com.example.cyberstudent.dto.request.HocSinhRequest;
import com.example.cyberstudent.dto.response.DSLop;
import com.example.cyberstudent.dto.response.HocSinhResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.entity.HocSinh;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.service.ExcelExportService;
import com.example.cyberstudent.service.ExcelImportService;
import com.example.cyberstudent.service.HocSinhService;
import com.example.cyberstudent.service.KafkaProducerService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.cyberstudent.service.KafkaReplyTracker;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/hocsinh")
@RequiredArgsConstructor
public class HocSinhController {

    private final HocSinhService service;
    private final ExcelExportService excelExportService;
    private final ExcelImportService excelImportService;
    private final KafkaProducerService kafkaProducerService;
    private final KafkaReplyTracker kafkaReplyTracker;

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping
    public PageResponse<HocSinh> layDanhSach(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String maLop,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return service.getPage(keyword, maLop, page, size);
    }

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping("/chi-tiet")
    public PageResponse<HocSinhResponse> layDanhSachChiTiet(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAllHocSinhWithDetails(keyword, page, size);
    }

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping("/danh-sach-lop")
    public PageResponse<DSLop> getDanhSachTheoLop(
            @RequestParam(required = false) String maLop,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getDSLop(maLop, page, size);
    }

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping("/{maHs}")
    public HocSinh layMot(@PathVariable String maHs) {
        return service.getById(maHs)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay hoc sinh: " + maHs));
    }

    @PreAuthorize("hasAuthority('WRITE_HOCSINH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HocSinh them(@Valid @RequestBody HocSinhRequest request) {
        return service.create(request);
    }

    @PreAuthorize("hasAuthority('WRITE_HOCSINH')")
    @PutMapping("/{maHs}")
    public HocSinh sua(@PathVariable String maHs, @Valid @RequestBody HocSinhRequest request) {
        return service.update(maHs, request);
    }

    @PreAuthorize("hasAuthority('WRITE_HOCSINH')")
    @DeleteMapping("/{maHs}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void xoa(@PathVariable String maHs) {
        service.delete(maHs);
    }

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping("/export")
    public void exportHocSinh(
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) throws IOException {
        excelExportService.exportReportHocSinhChiTiet(response, keyword);
    }

    @PreAuthorize("hasAuthority('READ_HOCSINH')")
    @GetMapping("/export-dslop")
    public void exportDsLop(@RequestParam(required = false) String maLop, HttpServletResponse response) throws IOException {
        excelExportService.exportReportDsLop(response, maLop);
    }

    @PreAuthorize("hasAuthority('WRITE_HOCSINH')")
    @PostMapping("/import")
    public org.springframework.http.ResponseEntity<String> importHocSinhAsyn(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws IOException {
        java.io.File tempFile = java.io.File.createTempFile("import_hocsinh_", ".xlsx");
        file.transferTo(tempFile.toPath());
        
        try {
            excelImportService.validateHeaders(tempFile, java.util.List.of("Mã Học Sinh", "Tên Học Sinh", "Ngày Sinh", "Mã Lớp", "Ghi Chú"));
        } catch (IllegalArgumentException e) {
            tempFile.delete();
            return org.springframework.http.ResponseEntity.badRequest().body(e.getMessage());
        }

        String jobId = UUID.randomUUID().toString();
        CompletableFuture<String> future = kafkaReplyTracker.createTracker(jobId);
        String payload = jobId + "|" + tempFile.getAbsolutePath();
        kafkaProducerService.sendImportRequest("hocsinh", payload);
        
        try {
            String result = future.get(30, TimeUnit.SECONDS);
            return org.springframework.http.ResponseEntity.ok(result);
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
            return org.springframework.http.ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hoặc timeout khi import: " + e.getMessage());
        }
    }
}
