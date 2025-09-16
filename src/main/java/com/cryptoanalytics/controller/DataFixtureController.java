package com.cryptoanalytics.controller;

import com.cryptoanalytics.service.DataFixtureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/fixtures")
@RequiredArgsConstructor
public class DataFixtureController {
    
    private final DataFixtureService fixtureService;
    
    @PostMapping("/analytics")
    public ResponseEntity<Map<String, String>> generateAnalyticsData() {
        try {
            fixtureService.generateAnalyticsData();
            return ResponseEntity.ok(Map.of("message", "Analytics data generated successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to generate analytics data: " + e.getMessage()));
        }
    }
    
    @PostMapping("/alerts")
    public ResponseEntity<Map<String, String>> generateAlertsData() {
        try {
            fixtureService.generateAlertsData();
            return ResponseEntity.ok(Map.of("message", "Alerts data generated successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to generate alerts data: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/all")
    public ResponseEntity<Map<String, String>> clearAllData() {
        try {
            fixtureService.clearAllData();
            return ResponseEntity.ok(Map.of("message", "All data cleared successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to clear data: " + e.getMessage()));
        }
    }
}
