package com.example.instructions.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Platform-specific JSON representation of a trade.
 * This format is published to Kafka topic instructions.outbound.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformTrade {
    
    @JsonProperty("platform_id")
    private String platformId;
    
    @JsonProperty("trade")
    private Trade trade;
    
    // Nested trade details with masked account
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Trade {
        @JsonProperty("account")
        private String account;
        
        @JsonProperty("security")
        private String security;
        
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("amount")
        private Double amount;
        
        @JsonProperty("timestamp")
        private String timestamp;
    }
}

