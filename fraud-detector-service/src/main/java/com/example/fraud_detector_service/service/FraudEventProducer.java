package com.example.fraud_detector_service.service;


import com.example.fraud_detector_service.model.FraudEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class FraudEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FraudEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                              @Value("${fraud.kafka.fraud-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void sendFraudEvent(FraudEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            // ключ по ip или userId
            String key = event.getIp() != null ? event.getIp() : event.getUserId();
            kafkaTemplate.send(topic, key, payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize FraudEvent", e);
        }
    }
}