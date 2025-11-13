package com.example.instructions.service;

import com.example.instructions.model.PlatformTrade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaPublisher {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${kafka.topic.outbound}")
    private String outboundTopic;
    
    public void publishTrade(PlatformTrade platformTrade) {
        try {
            String message = objectMapper.writeValueAsString(platformTrade);
            String key = platformTrade.getPlatformId();
            
            kafkaTemplate.send(outboundTopic, key, message);
            log.info("Published trade: {}", key);
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize trade to JSON", e);
            throw new RuntimeException("Failed to publish trade", e);
        }
    }
}

