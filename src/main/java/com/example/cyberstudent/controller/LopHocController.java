package com.example.cyberstudent.controller;

import com.example.cyberstudent.dto.request.LopHocRequest;
import com.example.cyberstudent.dto.response.LopHocResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.service.ExcelImportService;
import com.example.cyberstudent.service.KafkaProducerService;
import com.example.cyberstudent.service.LopHocService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.cyberstudent.service.KafkaReplyTracker;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/lophoc")
@RequiredArgsConstructor
public class LopHocController {

    private final LopHocService service;
    private final ExcelImportService excelImportService;
    private final KafkaProducerService kafkaProducerService;
    private final KafkaReplyTracker kafkaReplyTracker;

    @PreAuthorize("hasAuthority('READ_LOPHOC')")
    @GetMapping
    public PageResponse<LopHocResponse> layDanhSach(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String maGiangVien,
            @RequestParam(required = false) Boolean loaiLop,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getPage(keyword, maGiangVien, loaiLop, page, size);
    }

    @PreAuthorize("hasAuthority('READ_LOPHOC')")
    @GetMapping("/{maLop}")
    public LopHocResponse layMot(@PathVariable String maLop) {
        return service.getById(maLop)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay lop hoc: " + maLop));
    }

    @PreAuthorize("hasAuthority('WRITE_LOPHOC')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LopHocResponse them(@Valid @RequestBody LopHocRequest request) {
        return service.create(request);
    }

    @PreAuthorize("hasAuthority('WRITE_LOPHOC')")
    @PutMapping("/{maLop}")
    public LopHocResponse sua(@PathVariable String maLop, @Valid @RequestBody LopHocRequest request) {
        return service.update(maLop, request);
    }

    @PreAuthorize("hasAuthority('WRITE_LOPHOC')")
    @DeleteMapping("/{maLop}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String maLop) {
        service.delete(maLop);
    }

    @PreAuthorize("hasAuthority('WRITE_LOPHOC')")
    @PostMapping("/import")
    public ResponseEntity<String> importAsyn(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws IOException {
        java.io.File tempFile = java.io.File.createTempFile("import_lophoc_", ".xlsx");
        file.transferTo(tempFile.toPath());
        
        try {
            excelImportService.validateHeaders(tempFile, java.util.List.of("Mã Lớp", "Tên Lớp", "Mã Giảng Viên", "Số Học Sinh"));
        } catch (IllegalArgumentException e) {
            tempFile.delete();
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        String jobId = UUID.randomUUID().toString();
        CompletableFuture<String> future = kafkaReplyTracker.createTracker(jobId);
        String payload = jobId + "|" + tempFile.getAbsolutePath();
        kafkaProducerService.sendImportRequest("lophoc", payload);
        
        try {
            String result = future.get(30, TimeUnit.SECONDS);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hoặc timeout khi import: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAuthority('WRITE_LOPHOC')")
    @PostMapping(value = "/{maLop}/anh", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> uploadAnh(
            @PathVariable String maLop,
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File anh khong duoc de trong");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File phai la anh");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    String.format("Anh khong duoc vuot qua 5MB (hien tai: %.1fMB)", file.getSize() / 1024.0 / 1024.0));
        }

        service.saveAnhLop(maLop, file.getBytes(), contentType);
        return ResponseEntity.ok(Map.of("message", "Da luu anh lop hoc thanh cong"));
    }

    @PreAuthorize("hasAuthority('READ_LOPHOC')")
    @GetMapping("/{maLop}/anh")
    public ResponseEntity<byte[]> getAnh(@PathVariable String maLop) {
        byte[] data = service.getAnhLop(maLop);
        if (data == null || data.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String contentType = service.getAnhContentType(maLop);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType != null ? contentType : "image/jpeg"));
        headers.setContentLength(data.length);
        headers.setCacheControl("max-age=3600");
        return ResponseEntity.ok().headers(headers).body(data);
    }
}
