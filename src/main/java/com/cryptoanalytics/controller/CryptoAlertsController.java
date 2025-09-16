package com.cryptoanalytics.controller;

import com.cryptoanalytics.dto.AlertsResponseDto;
import com.cryptoanalytics.service.CryptoAlertsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@Tag(name = "Crypto Alerts", description = "API for cryptocurrency price alerts")
public class CryptoAlertsController {
    
    private final CryptoAlertsService alertsService;
    
    @Operation(summary = "Get latest crypto alerts", description = "Get latest crypto price alerts with sub-1-second performance for frontend")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved alerts"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<AlertsResponseDto> getAlerts(
            @Parameter(description = "Number of alerts to return (1-200)")
            @RequestParam(required = false, defaultValue = "2") Integer limit) {
        try {
            AlertsResponseDto result = alertsService.getAlerts(limit);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
