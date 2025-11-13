package com.example.instructions.controller;

import com.example.instructions.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
@Tag(name = "Trade Controller", description = "APIs for trade instruction processing")
public class TradeController {
    
    private final TradeService tradeService;
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload trade instructions file (CSV or JSON)")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        String filename = file.getOriginalFilename();
        
        if (filename == null || (!filename.endsWith(".csv") && !filename.endsWith(".json"))) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Only CSV and JSON files are supported"));
        }
        
        try {
            tradeService.processFileUpload(file);
            return ResponseEntity.ok(Map.of("message", "File processed successfully"));
        } catch (Exception e) {
            log.error("Error processing file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping
    @Operation(summary = "Get all processed trades (for auditing)")
    public ResponseEntity<Map<String, Object>> getAllTrades() {
        return ResponseEntity.ok(Map.of(
            "trades", tradeService.getAllTradesForApi(),
            "count", tradeService.getAllTradesForApi().size()
        ));
    }
}

