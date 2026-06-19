package com.example.cyberstudent.controller;

import com.example.cyberstudent.dto.request.GiaoVienRequest;
import com.example.cyberstudent.dto.response.GiaoVienResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.entity.GiaoVien;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.service.ExcelExportService;
import com.example.cyberstudent.service.ExcelImportService;
import com.example.cyberstudent.service.GiaoVienService;
import com.example.cyberstudent.service.KafkaProducerService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.cyberstudent.service.KafkaReplyTracker;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/giaovien")
@RequiredArgsConstructor
public class GiaoVienController {

    private final GiaoVienService service;
    private final ExcelExportService excelExportService;
    private final ExcelImportService excelImportService;
    private final KafkaProducerService kafkaProducerService;
    private final KafkaReplyTracker kafkaReplyTracker;

    @PreAuthorize("hasAuthority('READ_GIAOVIEN')")
    @GetMapping
    public PageResponse<GiaoVien> layDanhSach(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer tuoiMin,
            @RequestParam(required = false) Integer tuoiMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getPage(keyword, tuoiMin, tuoiMax, page, size);
    }

    @PreAuthorize("hasAuthority('READ_GIAOVIEN')")
    @GetMapping("/co-tu-2-lop")
    public List<GiaoVienResponse> layGiaoVienCoTu2LopTroLen() {
        return service.getGiaoVienCoTu2LopTroLen();
    }

    @PreAuthorize("hasAuthority('READ_GIAOVIEN')")
    @GetMapping("/{maGv}")
    public GiaoVien layMot(@PathVariable String maGv) {
        return service.getById(maGv)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay giao vien: " + maGv));
    }

    @PreAuthorize("hasAuthority('WRITE_GIAOVIEN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GiaoVien them(@Valid @RequestBody GiaoVienRequest request) {
        return service.create(request);
    }

    @PreAuthorize("hasAuthority('WRITE_GIAOVIEN')")
    @PutMapping("/{maGv}")
    public GiaoVien sua(@PathVariable String maGv, @Valid @RequestBody GiaoVienRequest request) {
        return service.update(maGv, request);
    }

    @PreAuthorize("hasAuthority('WRITE_GIAOVIEN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    @PreAuthorize("hasAuthority('WRITE_GIAOVIEN')")
    @PostMapping("/import")
    public org.springframework.http.ResponseEntity<String> importAsyn(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws IOException {
        java.io.File tempFile = java.io.File.createTempFile("import_giaovien_", ".xlsx");
        file.transferTo(tempFile.toPath());
        
        try {
            excelImportService.validateHeaders(tempFile, java.util.List.of("Mã Giáo Viên", "Tên Giáo Viên", "Tuổi"));
        } catch (IllegalArgumentException e) {
            tempFile.delete();
            return org.springframework.http.ResponseEntity.badRequest().body(e.getMessage());
        }

        String jobId = UUID.randomUUID().toString();
        CompletableFuture<String> future = kafkaReplyTracker.createTracker(jobId);
        String payload = jobId + "|" + tempFile.getAbsolutePath();
        kafkaProducerService.sendImportRequest("giaovien", payload);
        
        try {
            String result = future.get(30, TimeUnit.SECONDS);
            return org.springframework.http.ResponseEntity.ok(result);
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
            return org.springframework.http.ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hoặc timeout khi import: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAuthority('READ_GIAOVIEN')")
    @GetMapping("/export-gv2")
    public void exportGv2(HttpServletResponse response) throws IOException {
        excelExportService.exportReportGv2Lop(response);
    }

    @PreAuthorize("hasAuthority('READ_GIAOVIEN')")
    @GetMapping("/export-dslop")
    public void exportDsLop(@RequestParam(required = false) String maLop, HttpServletResponse response) throws IOException {
        excelExportService.exportReportDsLop(response, maLop);
    }
}
