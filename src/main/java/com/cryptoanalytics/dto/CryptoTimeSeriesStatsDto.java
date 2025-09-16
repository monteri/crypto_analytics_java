package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CryptoTimeSeriesStatsDto {
    private String symbol; // Cryptocurrency symbol (e.g., BTCUSDT)
    private String periodType; // Type of time period: 'hourly', 'daily', or 'monthly'
    private List<TimeSeriesDataPointDto> timeSeries; // Array of time-based price data
}
