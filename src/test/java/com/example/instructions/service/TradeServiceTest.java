package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {

    @Mock
    private TradeTransformer tradeTransformer;

    @Mock
    private KafkaPublisher kafkaPublisher;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private TradeService tradeService;

    @Test
    void testProcessTrade() {
        CanonicalTrade canonical = CanonicalTrade.builder()
            .tradeId("T123")
            .accountNumber("123456789")
            .platformId("ACCT123")
            .build();
        
        PlatformTrade platform = PlatformTrade.builder().build();
        when(tradeTransformer.toPlatformFormat(canonical)).thenReturn(platform);
        
        tradeService.processTrade(canonical);
        
        verify(kafkaPublisher, times(1)).publishTrade(platform);
    }
}

