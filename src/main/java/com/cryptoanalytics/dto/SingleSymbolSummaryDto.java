package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SingleSymbolSummaryDto {
    private String symbol; // Cryptocurrency symbol (e.g., BTCUSDT)
    private Double currentPrice; // Current/latest price
    private Double dailyAvg; // Daily average price
    private Double dailyMin; // Daily minimum price
    private Double dailyMax; // Daily maximum price
    private Double openingPrice; // Opening price for the day
    private Double dailyChangePercent; // Daily price change percentage
    private Integer numUpdates; // Number of price updates
}
