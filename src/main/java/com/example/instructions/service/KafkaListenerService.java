package com.example.instructions.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaListenerService {
    
    private final TradeService tradeService;
    
    // Listens to inbound Kafka topic and processes messages
    @KafkaListener(topics = "${kafka.topic.inbound}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTradeInstruction(String message) {
        log.info("Received message from Kafka");
        try {
            tradeService.processKafkaMessage(message);
        } catch (Exception e) {
            log.error("Error processing Kafka message", e);
        }
    }
}

