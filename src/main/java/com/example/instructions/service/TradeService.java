package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeService {
    
    private final TradeTransformer tradeTransformer;
    private final KafkaPublisher kafkaPublisher;
    private final ObjectMapper objectMapper;
    
    // Thread-safe in-memory storage for trades
    private final Map<String, CanonicalTrade> canonicalTradeStore = new ConcurrentHashMap<>();
    
    // Routes file to CSV or JSON processor based on extension
    public void processFileUpload(MultipartFile file) {
        String filename = file.getOriginalFilename();
        log.info("Processing file: {}", filename);
        
        try {
            if (filename != null && filename.endsWith(".csv")) {
                processCsvFile(file);
            } else if (filename != null && filename.endsWith(".json")) {
                processJsonFile(file);
            } else {
                throw new IllegalArgumentException("Unsupported file format");
            }
        } catch (Exception e) {
            log.error("Error processing file: {}", filename, e);
            throw new RuntimeException("Failed to process file", e);
        }
    }
    
    // Streams CSV rows without loading entire file into memory
    private void processCsvFile(MultipartFile file) throws Exception {
        CsvMapper csvMapper = new CsvMapper();
        CsvSchema schema = CsvSchema.emptySchema().withHeader();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            Iterator<Map<String, String>> iterator = csvMapper.readerFor(Map.class)
                .with(schema)
                .readValues(reader);
            
            while (iterator.hasNext()) {
                Map<String, String> row = iterator.next();
                processCsvRow(row);
            }
        }
    }
    
    // Processes single CSV row
    private void processCsvRow(Map<String, String> row) {
        String accountNumber = row.get("account_number");
        String amount = row.get("amount");
        
        if (isMissingRequiredFields(accountNumber, amount)) {
            return;
        }
        
        createAndProcessTrade(
            accountNumber,
            row.get("security_id"),
            row.get("trade_type"),
            Double.parseDouble(amount),
            row.get("timestamp"),
            row.get("platform_id"),
            "FILE"
        );
    }
    
    // Parses JSON file (single object or array)
    private void processJsonFile(MultipartFile file) throws Exception {
        JsonNode root = objectMapper.readTree(file.getInputStream());
        
        if (root.isArray()) {
            for (JsonNode node : root) {
                processJsonNode(node, "FILE");
            }
        } else {
            processJsonNode(root, "FILE");
        }
    }
    
    // Processes JSON node
    private void processJsonNode(JsonNode node, String source) {
        if (!node.has("account_number") || !node.has("amount")) {
            return;
        }
        
        createAndProcessTrade(
            node.get("account_number").asText(),
            node.get("security_id").asText(),
            node.get("trade_type").asText(),
            node.get("amount").asDouble(),
            node.get("timestamp").asText(),
            node.get("platform_id").asText(),
            source
        );
    }
    
    // Processes Kafka message
    public void processKafkaMessage(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            processJsonNode(node, "KAFKA");
        } catch (Exception e) {
            log.error("Error processing Kafka message", e);
            throw new RuntimeException("Failed to process Kafka message", e);
        }
    }
    
    // Validates required fields
    private boolean isMissingRequiredFields(String accountNumber, String amount) {
        if (accountNumber == null || accountNumber.trim().isEmpty() || 
            amount == null || amount.trim().isEmpty()) {
            log.warn("Skipping row with missing required fields");
            return true;
        }
        return false;
    }
    
    // Creates canonical trade and processes it
    private void createAndProcessTrade(String accountNumber, String securityId,
                                       String tradeType, Double amount,
                                       String timestamp, String platformId,
                                       String source) {
        CanonicalTrade canonical = tradeTransformer.toCanonical(
            accountNumber, securityId, tradeType, amount, timestamp, platformId, source
        );
        processTrade(canonical);
    }
    
    // Stores trade and publishes to Kafka
    public void processTrade(CanonicalTrade canonicalTrade) {
        log.info("Processing trade: {}", canonicalTrade.getTradeId());
        
        canonicalTradeStore.put(canonicalTrade.getTradeId(), canonicalTrade);
        
        PlatformTrade platformTrade = tradeTransformer.toPlatformFormat(canonicalTrade);
        kafkaPublisher.publishTrade(platformTrade);
        
        log.info("Trade processed successfully: {}", canonicalTrade.getTradeId());
    }
    
    // Returns all trades in platform format for auditing
    public List<PlatformTrade> getAllTradesForApi() {
        return canonicalTradeStore.values().stream()
            .map(tradeTransformer::toPlatformFormat)
            .toList();
    }
}

