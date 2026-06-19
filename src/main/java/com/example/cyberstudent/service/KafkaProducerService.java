package com.example.cyberstudent.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendImportRequest(String type, String filePath) {
        String topicName = "import_" + type.toLowerCase() + "_topic";
        kafkaTemplate.send(topicName, filePath);
        kafkaTemplate.flush();
    }
}
