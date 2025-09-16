package com.cryptoanalytics.service;

import com.cryptoanalytics.dto.*;
import com.cryptoanalytics.model.TimeSeriesDataPoint;
import com.cryptoanalytics.repository.TimeSeriesDataPointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoAnalyticsService {
    
    private final TimeSeriesDataPointRepository repository;
    
    public CryptoTimeSeriesStatsDto getDailyStats(String symbol, Integer limit) {
        String normalizedSymbol = normalizeSymbol(symbol);
        int actualLimit = Math.min(Math.max(limit != null ? limit : 30, 1), 200);
        
        List<TimeSeriesDataPoint> dataPoints = repository.findBySymbolAndPeriodTypeOrderByTimestampDesc(normalizedSymbol, "daily");
        
        if (dataPoints.isEmpty()) {
            throw new RuntimeException("Daily stats for '" + symbol + "' not found");
        }
        
        List<TimeSeriesDataPointDto> timeSeries = dataPoints.stream()
                .limit(actualLimit)
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        return new CryptoTimeSeriesStatsDto(normalizedSymbol, "daily", timeSeries);
    }
    
    public CryptoTimeSeriesStatsDto getMonthlyStats(String symbol, Integer limit) {
        String normalizedSymbol = normalizeSymbol(symbol);
        int actualLimit = Math.min(Math.max(limit != null ? limit : 12, 1), 200);
        
        List<TimeSeriesDataPoint> dataPoints = repository.findBySymbolAndPeriodTypeOrderByTimestampDesc(normalizedSymbol, "monthly");
        
        if (dataPoints.isEmpty()) {
            throw new RuntimeException("Monthly stats for '" + symbol + "' not found");
        }
        
        List<TimeSeriesDataPointDto> timeSeries = dataPoints.stream()
                .limit(actualLimit)
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        return new CryptoTimeSeriesStatsDto(normalizedSymbol, "monthly", timeSeries);
    }
    
    public CryptoTimeSeriesStatsDto getHourlyStats(String symbol, Integer limit) {
        String normalizedSymbol = normalizeSymbol(symbol);
        int actualLimit = Math.min(Math.max(limit != null ? limit : 24, 1), 200);
        
        List<TimeSeriesDataPoint> dataPoints = repository.findBySymbolAndPeriodTypeOrderByTimestampDesc(normalizedSymbol, "hourly");
        
        if (dataPoints.isEmpty()) {
            throw new RuntimeException("Hourly stats for '" + symbol + "' not found");
        }
        
        List<TimeSeriesDataPointDto> timeSeries = dataPoints.stream()
                .limit(actualLimit)
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        return new CryptoTimeSeriesStatsDto(normalizedSymbol, "hourly", timeSeries);
    }
    
    public AllSymbolsSummaryDto getAllSymbolsSummary() {
        List<String> symbols = repository.findDistinctSymbols();
        List<TimeSeriesDataPoint> allData = repository.findLatestDailyForSymbols(symbols);
        
        // Group by symbol and get the latest record for each
        Map<String, TimeSeriesDataPoint> latestBySymbol = allData.stream()
                .collect(Collectors.groupingBy(
                        TimeSeriesDataPoint::getSymbol,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .max((a, b) -> Long.compare(a.getTimestamp(), b.getTimestamp()))
                                        .orElse(null)
                        )
                ));
        
        List<SymbolSummaryDto> summaries = latestBySymbol.values().stream()
                .filter(Objects::nonNull)
                .map(this::convertToSymbolSummaryDto)
                .collect(Collectors.toList());
        
        return new AllSymbolsSummaryDto(summaries);
    }
    
    public SingleSymbolSummaryDto getSingleSymbolSummary(String symbol) {
        String normalizedSymbol = normalizeSymbol(symbol);
        List<TimeSeriesDataPoint> latestDataList = repository.findLatestDailyBySymbol(normalizedSymbol);
        
        if (latestDataList.isEmpty()) {
            throw new RuntimeException("Symbol '" + symbol + "' not found");
        }
        
        TimeSeriesDataPoint latestData = latestDataList.get(0);
        return convertToSingleSymbolSummaryDto(latestData);
    }
    
    private String normalizeSymbol(String symbol) {
        String symbolUpper = symbol.toUpperCase();
        if (!symbolUpper.endsWith("USDT")) {
            symbolUpper = symbolUpper + "USDT";
        }
        return symbolUpper;
    }
    
    private TimeSeriesDataPointDto convertToDto(TimeSeriesDataPoint entity) {
        return new TimeSeriesDataPointDto(
                entity.getTimestamp(),
                entity.getPeriod(),
                entity.getPrice(),
                entity.getAvgPrice(),
                entity.getMinPrice(),
                entity.getMaxPrice(),
                entity.getOpeningPrice(),
                entity.getDailyChangePercent(),
                entity.getMonthlyChangePercent(),
                entity.getHourlyChangePercent(),
                entity.getNumUpdates(),
                entity.getVolume()
        );
    }
    
    private SymbolSummaryDto convertToSymbolSummaryDto(TimeSeriesDataPoint entity) {
        Double openingPrice = entity.getOpeningPrice() != null && entity.getOpeningPrice() > 0 ? entity.getOpeningPrice() : entity.getPrice();
        Double dailyChangePercent = openingPrice > 0 ? ((entity.getPrice() - openingPrice) / openingPrice * 100) : 0.0;
        
        return new SymbolSummaryDto(
                entity.getSymbol(),
                entity.getPrice(),
                entity.getAvgPrice(),
                entity.getMinPrice(),
                entity.getMaxPrice(),
                openingPrice,
                Math.round(dailyChangePercent * 100.0) / 100.0
        );
    }
    
    private SingleSymbolSummaryDto convertToSingleSymbolSummaryDto(TimeSeriesDataPoint entity) {
        Double openingPrice = entity.getOpeningPrice() != null && entity.getOpeningPrice() > 0 ? entity.getOpeningPrice() : entity.getPrice();
        Double dailyChangePercent = openingPrice > 0 ? ((entity.getPrice() - openingPrice) / openingPrice * 100) : 0.0;
        
        return new SingleSymbolSummaryDto(
                entity.getSymbol(),
                entity.getPrice(),
                entity.getAvgPrice(),
                entity.getMinPrice(),
                entity.getMaxPrice(),
                openingPrice,
                Math.round(dailyChangePercent * 100.0) / 100.0,
                entity.getNumUpdates()
        );
    }
}
