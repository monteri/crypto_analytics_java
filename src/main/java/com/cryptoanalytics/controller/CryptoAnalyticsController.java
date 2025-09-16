package com.cryptoanalytics.controller;

import com.cryptoanalytics.dto.*;
import com.cryptoanalytics.service.CryptoAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crypto/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
@Tag(name = "Crypto Analytics", description = "API for cryptocurrency analytics and statistics")
public class CryptoAnalyticsController {
    
    private final CryptoAnalyticsService analyticsService;
    
    @Operation(summary = "Get daily statistics", description = "Get daily statistics for a specific crypto symbol for the past month (30 days)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved daily statistics"),
            @ApiResponse(responseCode = "404", description = "Daily stats for symbol not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/daily/{symbol}")
    public ResponseEntity<CryptoTimeSeriesStatsDto> getDailyStats(
            @Parameter(description = "Cryptocurrency symbol (e.g., BTC, ETH)", required = true)
            @PathVariable String symbol,
            @Parameter(description = "Number of days to return (1-200)")
            @RequestParam(required = false, defaultValue = "30") Integer limit) {
        try {
            CryptoTimeSeriesStatsDto result = analyticsService.getDailyStats(symbol, limit);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/monthly/{symbol}")
    public ResponseEntity<CryptoTimeSeriesStatsDto> getMonthlyStats(
            @PathVariable String symbol,
            @RequestParam(required = false, defaultValue = "12") Integer limit) {
        try {
            CryptoTimeSeriesStatsDto result = analyticsService.getMonthlyStats(symbol, limit);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/hourly/{symbol}")
    public ResponseEntity<CryptoTimeSeriesStatsDto> getHourlyStats(
            @PathVariable String symbol,
            @RequestParam(required = false, defaultValue = "24") Integer limit) {
        try {
            CryptoTimeSeriesStatsDto result = analyticsService.getHourlyStats(symbol, limit);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @Operation(summary = "Get all symbols summary", description = "Get latest stats summary for all symbols with daily change percent")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all symbols summary"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/summary")
    public ResponseEntity<AllSymbolsSummaryDto> getAllSymbolsSummary() {
        try {
            AllSymbolsSummaryDto result = analyticsService.getAllSymbolsSummary();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/summary/{symbol}")
    public ResponseEntity<SingleSymbolSummaryDto> getSingleSymbolSummary(@PathVariable String symbol) {
        try {
            SingleSymbolSummaryDto result = analyticsService.getSingleSymbolSummary(symbol);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
