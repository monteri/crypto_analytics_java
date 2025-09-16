package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeSeriesDataPointDto {
    private Long timestamp; // Unix timestamp in milliseconds
    private String period; // Formatted period string (YYYY-MM-DD, YYYY-MM, or YYYY-MM-DD HH:00)
    private Double price; // Latest price for the period
    private Double avgPrice; // Average price for the period
    private Double minPrice; // Minimum price for the period
    private Double maxPrice; // Maximum price for the period
    private Double openingPrice; // Opening price for the period
    private Double dailyChangePercent; // Daily change percentage
    private Double monthlyChangePercent; // Monthly change percentage
    private Double hourlyChangePercent; // Hourly change percentage
    private Integer numUpdates; // Number of price updates in the period
    private Double volume; // Simulated trading volume
}
