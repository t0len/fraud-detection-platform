package com.example.fraud_detector_service.kafka;

import com.example.fraud_detector_service.model.AuthEvent;
import com.example.fraud_detector_service.service.FraudDetectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuthEventsListener {

    private static final Logger log = LoggerFactory.getLogger(AuthEventsListener.class);

    private final FraudDetectionService fraudDetectionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${fraud.kafka.auth-topic}")
    private String authTopic;

    public AuthEventsListener(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @KafkaListener(
            topics = "${fraud.kafka.auth-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMessage(ConsumerRecord<String, String> record) {
        String value = record.value();
        try {
            AuthEvent event = objectMapper.readValue(value, AuthEvent.class);
            log.debug("Received AuthEvent from Kafka topic {}: {}", authTopic, value);
            fraudDetectionService.processAuthEvent(event);
        } catch (Exception e) {
            log.error("Failed to parse AuthEvent from message: {}", value, e);
        }
    }
}
