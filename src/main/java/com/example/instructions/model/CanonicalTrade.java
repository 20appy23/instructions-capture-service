package com.example.instructions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Internal normalized format for trade data.
 * Stored in memory for auditing and used before publishing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CanonicalTrade {
    
    private String tradeId;
    private String accountNumber;  // Full account (masked in API responses)
    private String securityId;
    private String tradeType;
    private Double amount;
    private LocalDateTime timestamp;
    private String platformId;
    
    private String sourceType;  // "FILE" or "KAFKA"
    private LocalDateTime processedAt;
}

