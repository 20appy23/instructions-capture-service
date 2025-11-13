package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class TradeTransformer {
    
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    // Masks account to show last 4 digits only
    public String maskAccountNumber(String accountNumber) {
        if (accountNumber.length() <= 4) {
            return accountNumber;
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
    
    // Converts security ID to uppercase and validates format (ABC123)
    public String normalizeSecurityId(String securityId) {
        String normalized = securityId.toUpperCase().trim();
        
        if (!normalized.matches("^[A-Z]{3}\\d{3}$")) {
            throw new IllegalArgumentException("Security ID must be 3 letters followed by 3 digits (e.g., ABC123)");
        }
        
        return normalized;
    }
    
    // Converts Buy→B, Sell→S
    public String normalizeTradeType(String tradeType) {
        return switch (tradeType.trim().toLowerCase()) {
            case "buy" -> "B";
            case "sell" -> "S";
            default -> tradeType.toUpperCase();
        };
    }
    
    // Creates canonical trade from raw input data
    public CanonicalTrade toCanonical(String accountNumber, String securityId, 
                                       String tradeType, Double amount, 
                                       String timestamp, String platformId,
                                       String sourceType) {
        validateInput(accountNumber, securityId, tradeType, amount);
        
        LocalDateTime parsedTimestamp = timestamp != null ? 
            LocalDateTime.parse(timestamp, ISO_FORMATTER) : LocalDateTime.now();
        
        return CanonicalTrade.builder()
            .tradeId(UUID.randomUUID().toString())
            .accountNumber(accountNumber)
            .securityId(normalizeSecurityId(securityId))
            .tradeType(normalizeTradeType(tradeType))
            .amount(amount)
            .timestamp(parsedTimestamp)
            .platformId(platformId)
            .sourceType(sourceType)
            .processedAt(LocalDateTime.now())
            .build();
    }
    
    // Converts canonical to platform JSON with masked account
    public PlatformTrade toPlatformFormat(CanonicalTrade canonical) {
        return PlatformTrade.builder()
            .platformId(canonical.getPlatformId())
            .trade(PlatformTrade.Trade.builder()
                .account(maskAccountNumber(canonical.getAccountNumber()))
                .security(canonical.getSecurityId())
                .type(canonical.getTradeType())
                .amount(canonical.getAmount())
                .timestamp(canonical.getTimestamp().format(ISO_FORMATTER))
                .build())
            .build();
    }
    
    // Validates required fields before processing
    public void validateInput(String accountNumber, String securityId, 
                              String tradeType, Double amount) {
        validateField(accountNumber, "Account number");
        validateField(securityId, "Security ID");
        validateField(tradeType, "Trade type");
        
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
    
    private void validateField(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}

