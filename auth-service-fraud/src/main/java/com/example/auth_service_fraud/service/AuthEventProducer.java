package com.example.auth_service_fraud.service;

import com.example.auth_service_fraud.model.AuthEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuthEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public AuthEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                             @Value("${auth.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.objectMapper = new ObjectMapper();
    }

    public void sendAuthEvent(AuthEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.getUserId(), payload);
        } catch (JsonProcessingException e) {

            throw new RuntimeException("Failed to serialize AuthEvent", e);
        }
    }
}
