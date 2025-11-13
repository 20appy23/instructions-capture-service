package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TradeTransformerTest {

    private TradeTransformer tradeTransformer;

    @BeforeEach
    void setUp() {
        tradeTransformer = new TradeTransformer();
    }

    @Test
    void testMaskAccountNumber() {
        assertEquals("****6789", tradeTransformer.maskAccountNumber("123456789"));
        assertEquals("****1234", tradeTransformer.maskAccountNumber("987654321234"));
        assertEquals("1234", tradeTransformer.maskAccountNumber("1234"));
        assertEquals("123", tradeTransformer.maskAccountNumber("123"));
    }

    @Test
    void testNormalizeSecurityId() {
        assertEquals("ABC123", tradeTransformer.normalizeSecurityId("abc123"));
        assertEquals("XYZ456", tradeTransformer.normalizeSecurityId("xyz456"));
        assertEquals("DEF789", tradeTransformer.normalizeSecurityId("  def789  "));
    }
    
    @Test
    void testNormalizeSecurityIdRejectsInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.normalizeSecurityId("INVALID")
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.normalizeSecurityId("ABC12")
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.normalizeSecurityId("AB123")
        );
    }

    @Test
    void testNormalizeTradeType() {
        assertEquals("B", tradeTransformer.normalizeTradeType("Buy"));
        assertEquals("B", tradeTransformer.normalizeTradeType("buy"));
        assertEquals("S", tradeTransformer.normalizeTradeType("Sell"));
        assertEquals("S", tradeTransformer.normalizeTradeType("sell"));
    }

    @Test
    void testToCanonical() {
        CanonicalTrade trade = tradeTransformer.toCanonical(
            "123456789", "ABC123", "Buy", 100000.0,
            "2025-08-04T21:15:33", "ACCT123", "FILE"
        );
        
        assertNotNull(trade);
        assertEquals("123456789", trade.getAccountNumber());
        assertEquals("ABC123", trade.getSecurityId());
        assertEquals("B", trade.getTradeType());
        assertEquals(100000.0, trade.getAmount());
        assertEquals("ACCT123", trade.getPlatformId());
    }

    @Test
    void testToPlatformFormat() {
        CanonicalTrade canonical = tradeTransformer.toCanonical(
            "123456789", "ABC123", "Buy", 100000.0,
            "2025-08-04T21:15:33", "ACCT123", "FILE"
        );
        
        PlatformTrade platform = tradeTransformer.toPlatformFormat(canonical);
        
        assertNotNull(platform);
        assertEquals("ACCT123", platform.getPlatformId());
        assertEquals("****6789", platform.getTrade().getAccount());
        assertEquals("ABC123", platform.getTrade().getSecurity());
        assertEquals("B", platform.getTrade().getType());
    }

    @Test
    void testValidateInputRejectsNullAndEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput(null, "ABC123", "Buy", 1000.0)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput("", "ABC123", "Buy", 1000.0)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput("   ", "ABC123", "Buy", 1000.0)
        );
    }
    
    @Test
    void testValidateInputRejectsInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput("ACC123", "ABC123", "Buy", null)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput("ACC123", "ABC123", "Buy", 0.0)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            tradeTransformer.validateInput("ACC123", "ABC123", "Buy", -100.0)
        );
    }
}

