package com.example.cyberstudent.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final ExcelImportService excelImportService;
    private final KafkaReplyTracker kafkaReplyTracker;

    @KafkaListener(topics = "import_hocsinh_topic", groupId = "cyberstudent-group")
    public void consumeImportHocSinh(String payload) {
        String[] parts = payload.split("\\|", 2);
        if (parts.length < 2) return;
        String jobId = parts[0];
        String filePath = parts[1];
        
        try {
            int imported = excelImportService.importHocSinh(new File(filePath));
            kafkaReplyTracker.complete(jobId, "Import thành công " + imported + " học sinh!");
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
        }
    }

    @KafkaListener(topics = "import_giaovien_topic", groupId = "cyberstudent-group")
    public void consumeImportGiaoVien(String payload) {
        String[] parts = payload.split("\\|", 2);
        if (parts.length < 2) return;
        String jobId = parts[0];
        String filePath = parts[1];

        try {
            int imported = excelImportService.importGiaoVien(new File(filePath));
            kafkaReplyTracker.complete(jobId, "Import thành công " + imported + " giáo viên!");
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
        }
    }

    @KafkaListener(topics = "import_lophoc_topic", groupId = "cyberstudent-group")
    public void consumeImportLopHoc(String payload) {
        String[] parts = payload.split("\\|", 2);
        if (parts.length < 2) return;
        String jobId = parts[0];
        String filePath = parts[1];

        try {
            int imported = excelImportService.importLopHoc(new File(filePath));
            kafkaReplyTracker.complete(jobId, "Import thành công " + imported + " lớp học!");
        } catch (Exception e) {
            kafkaReplyTracker.fail(jobId, e);
        }
    }
}
