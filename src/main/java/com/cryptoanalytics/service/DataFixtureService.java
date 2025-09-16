package com.cryptoanalytics.service;

import com.cryptoanalytics.model.CryptoAlert;
import com.cryptoanalytics.model.TimeSeriesDataPoint;
import com.cryptoanalytics.repository.CryptoAlertRepository;
import com.cryptoanalytics.repository.TimeSeriesDataPointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataFixtureService {
    
    private final TimeSeriesDataPointRepository timeSeriesRepository;
    private final CryptoAlertRepository alertRepository;
    
    private final Random random = new Random();
    private final String[] symbols = {"BTCUSDT", "ETHUSDT", "ADAUSDT", "DOTUSDT", "LINKUSDT", "UNIUSDT", "LTCUSDT", "BCHUSDT", "XLMUSDT", "VETUSDT"};
    private final String[] alertTypes = {"price_increase", "price_decrease", "volume_spike", "volatility_alert"};
    private final String[] severities = {"low", "medium", "high", "critical"};
    
    @Transactional
    public void clearAllData() {
        log.info("Clearing all data...");
        alertRepository.deleteAll();
        timeSeriesRepository.deleteAll();
        log.info("All data cleared successfully");
    }
    
    @Transactional
    public void generateAnalyticsData() {
        log.info("Generating analytics data...");
        clearAllData();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneYearAgo = now.minusYears(1);
        
        List<TimeSeriesDataPoint> allDataPoints = new ArrayList<>();
        
        for (String symbol : symbols) {
            // Generate consistent price evolution for the symbol
            PriceEvolution priceEvolution = generatePriceEvolution(symbol, oneYearAgo, now);
            
            // Generate daily data using the price evolution
            generateDailyDataFromEvolution(symbol, priceEvolution, allDataPoints);
            
            // Generate monthly data using the price evolution
            generateMonthlyDataFromEvolution(symbol, priceEvolution, allDataPoints);
            
            // Generate hourly data using the price evolution (last 7 days)
            generateHourlyDataFromEvolution(symbol, priceEvolution, now.minusDays(7), now, allDataPoints);
        }
        
        timeSeriesRepository.saveAll(allDataPoints);
        log.info("Generated {} analytics data points", allDataPoints.size());
    }
    
    @Transactional
    public void generateAlertsData() {
        log.info("Generating alerts data...");
        
        List<CryptoAlert> alerts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        // Generate alerts for the last 30 days
        for (int i = 0; i < 100; i++) {
            String symbol = symbols[random.nextInt(symbols.length)];
            String alertType = alertTypes[random.nextInt(alertTypes.length)];
            String severity = severities[random.nextInt(severities.length)];
            
            // Random time within last 30 days
            LocalDateTime alertTime = now.minusDays(random.nextInt(30))
                    .minusHours(random.nextInt(24))
                    .minusMinutes(random.nextInt(60));
            
            double basePrice = getBasePriceForSymbol(symbol);
            double currentPrice = basePrice * (0.8 + random.nextDouble() * 0.4); // ±20% variation
            double changePercent = ((currentPrice - basePrice) / basePrice) * 100;
            
            String message = generateAlertMessage(symbol, alertType, currentPrice, changePercent);
            
            CryptoAlert alert = new CryptoAlert();
            alert.setSymbol(symbol);
            alert.setAlertType(alertType);
            alert.setAlertTime(alertTime.toEpochSecond(ZoneOffset.UTC) * 1000);
            alert.setCurrentPrice(currentPrice);
            alert.setThresholdPrice(basePrice);
            alert.setChangePercent(changePercent);
            alert.setMessage(message);
            alert.setSeverity(severity);
            alert.setIsRead(random.nextBoolean());
            
            alerts.add(alert);
        }
        
        alertRepository.saveAll(alerts);
        log.info("Generated {} alerts", alerts.size());
    }
    
    
    private double getBasePriceForSymbol(String symbol) {
        return switch (symbol) {
            case "BTCUSDT" -> 115000.0;
            case "ETHUSDT" -> 2500.0;
            case "ADAUSDT" -> 0.5;
            case "DOTUSDT" -> 7.0;
            case "LINKUSDT" -> 15.0;
            case "UNIUSDT" -> 6.0;
            case "LTCUSDT" -> 70.0;
            case "BCHUSDT" -> 250.0;
            case "XLMUSDT" -> 0.12;
            case "VETUSDT" -> 0.03;
            default -> 100.0;
        };
    }
    
    private String generateAlertMessage(String symbol, String alertType, double price, double changePercent) {
        return switch (alertType) {
            case "price_increase" -> String.format("%s price increased by %.2f%% to $%.2f", symbol, changePercent, price);
            case "price_decrease" -> String.format("%s price decreased by %.2f%% to $%.2f", symbol, Math.abs(changePercent), price);
            case "volume_spike" -> String.format("%s volume spike detected at $%.2f", symbol, price);
            case "volatility_alert" -> String.format("%s high volatility alert: %.2f%% change to $%.2f", symbol, Math.abs(changePercent), price);
            default -> String.format("%s alert: $%.2f (%.2f%%)", symbol, price, changePercent);
        };
    }
    
    // Inner class to hold price evolution data
    private static class PriceEvolution {
        private final List<PricePoint> priceTimeline;
        
        public PriceEvolution(List<PricePoint> priceTimeline) {
            this.priceTimeline = priceTimeline;
        }
        
        public List<PricePoint> getPriceTimeline() { return priceTimeline; }
        
        // Get price at specific date (or closest available)
        public double getPriceAt(LocalDateTime targetTime) {
            PricePoint closest = priceTimeline.get(0);
            long minDiff = Math.abs(targetTime.toEpochSecond(ZoneOffset.UTC) - closest.getTimestamp().toEpochSecond(ZoneOffset.UTC));
            
            for (PricePoint pricePoint : priceTimeline) {
                long diff = Math.abs(targetTime.toEpochSecond(ZoneOffset.UTC) - pricePoint.getTimestamp().toEpochSecond(ZoneOffset.UTC));
                if (diff < minDiff) {
                    minDiff = diff;
                    closest = pricePoint;
                }
            }
            
            return closest.getPrice();
        }
    }
    
    // Inner class to hold price point data
    private static class PricePoint {
        private final LocalDateTime timestamp;
        private final double price;
        
        public PricePoint(LocalDateTime timestamp, double price) {
            this.timestamp = timestamp;
            this.price = price;
        }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public double getPrice() { return price; }
    }
    
    private PriceEvolution generatePriceEvolution(String symbol, LocalDateTime start, LocalDateTime end) {
        double initialPrice = getBasePriceForSymbol(symbol);
        List<PricePoint> priceTimeline = new ArrayList<>();
        
        // Generate a single unified price evolution with daily granularity
        LocalDateTime current = start;
        double currentPrice = initialPrice;
        
        while (current.isBefore(end)) {
            // Daily price change: ±5% from previous day
            double dailyChange = (random.nextDouble() - 0.5) * 0.1; // -5% to +5%
            currentPrice = currentPrice * (1 + dailyChange);
            
            priceTimeline.add(new PricePoint(current, currentPrice));
            current = current.plusDays(1);
        }
        
        return new PriceEvolution(priceTimeline);
    }
    
    private void generateDailyDataFromEvolution(String symbol, PriceEvolution evolution, List<TimeSeriesDataPoint> allDataPoints) {
        for (PricePoint pricePoint : evolution.getPriceTimeline()) {
            double basePrice = pricePoint.getPrice();
            
            // Calculate other prices based on the base price
            double openingPrice = basePrice * (0.98 + random.nextDouble() * 0.04);
            double minPrice = basePrice * (0.95 + random.nextDouble() * 0.05);
            double maxPrice = basePrice * (1.0 + random.nextDouble() * 0.05);
            double avgPrice = (minPrice + maxPrice + basePrice) / 3;
            double dailyChangePercent = ((basePrice - openingPrice) / openingPrice) * 100;
            
            TimeSeriesDataPoint dataPoint = new TimeSeriesDataPoint();
            dataPoint.setSymbol(symbol);
            dataPoint.setPeriodType("daily");
            dataPoint.setTimestamp(pricePoint.getTimestamp().toEpochSecond(ZoneOffset.UTC) * 1000);
            dataPoint.setPeriod(pricePoint.getTimestamp().toLocalDate().toString());
            dataPoint.setPrice(basePrice);
            dataPoint.setAvgPrice(avgPrice);
            dataPoint.setMinPrice(minPrice);
            dataPoint.setMaxPrice(maxPrice);
            dataPoint.setOpeningPrice(openingPrice);
            dataPoint.setDailyChangePercent(dailyChangePercent);
            dataPoint.setNumUpdates(random.nextInt(100) + 50);
            dataPoint.setVolume(avgPrice * (10000 + random.nextInt(50000)));
            
            allDataPoints.add(dataPoint);
        }
    }
    
    private void generateMonthlyDataFromEvolution(String symbol, PriceEvolution evolution, List<TimeSeriesDataPoint> allDataPoints) {
        // Generate monthly data points by sampling from the unified timeline
        LocalDateTime start = evolution.getPriceTimeline().get(0).getTimestamp();
        LocalDateTime end = evolution.getPriceTimeline().get(evolution.getPriceTimeline().size() - 1).getTimestamp();
        
        LocalDateTime current = start.withDayOfMonth(1);
        while (current.isBefore(end)) {
            // Get the price from the unified timeline for this month
            double basePrice = evolution.getPriceAt(current);
            
            // Calculate other prices based on the base price
            double openingPrice = basePrice * (0.9 + random.nextDouble() * 0.2);
            double minPrice = basePrice * (0.8 + random.nextDouble() * 0.2);
            double maxPrice = basePrice * (1.0 + random.nextDouble() * 0.2);
            double avgPrice = (minPrice + maxPrice + basePrice) / 3;
            double monthlyChangePercent = ((basePrice - openingPrice) / openingPrice) * 100;
            
            TimeSeriesDataPoint dataPoint = new TimeSeriesDataPoint();
            dataPoint.setSymbol(symbol);
            dataPoint.setPeriodType("monthly");
            dataPoint.setTimestamp(current.toEpochSecond(ZoneOffset.UTC) * 1000);
            dataPoint.setPeriod(current.toLocalDate().toString().substring(0, 7)); // YYYY-MM
            dataPoint.setPrice(basePrice);
            dataPoint.setAvgPrice(avgPrice);
            dataPoint.setMinPrice(minPrice);
            dataPoint.setMaxPrice(maxPrice);
            dataPoint.setOpeningPrice(openingPrice);
            dataPoint.setMonthlyChangePercent(monthlyChangePercent);
            dataPoint.setNumUpdates(random.nextInt(1000) + 500);
            dataPoint.setVolume(avgPrice * (100000 + random.nextInt(500000)));
            
            allDataPoints.add(dataPoint);
            current = current.plusMonths(1);
        }
    }
    
    private void generateHourlyDataFromEvolution(String symbol, PriceEvolution evolution, LocalDateTime start, LocalDateTime end, List<TimeSeriesDataPoint> allDataPoints) {
        // Get the starting price from the unified timeline
        double basePrice = evolution.getPriceAt(start);
        
        LocalDateTime current = start;
        while (current.isBefore(end)) {
            // Hourly price change: ±1% from previous hour
            double hourlyChange = (random.nextDouble() - 0.5) * 0.02; // -1% to +1%
            basePrice = basePrice * (1 + hourlyChange);
            
            // Calculate other prices based on the base price
            double openingPrice = basePrice * (0.995 + random.nextDouble() * 0.01);
            double minPrice = basePrice * (0.99 + random.nextDouble() * 0.01);
            double maxPrice = basePrice * (1.0 + random.nextDouble() * 0.01);
            double avgPrice = (minPrice + maxPrice + basePrice) / 3;
            double hourlyChangePercent = ((basePrice - openingPrice) / openingPrice) * 100;
            
            TimeSeriesDataPoint dataPoint = new TimeSeriesDataPoint();
            dataPoint.setSymbol(symbol);
            dataPoint.setPeriodType("hourly");
            dataPoint.setTimestamp(current.toEpochSecond(ZoneOffset.UTC) * 1000);
            dataPoint.setPeriod(current.toString().substring(0, 13) + ":00"); // YYYY-MM-DD HH:00
            dataPoint.setPrice(basePrice);
            dataPoint.setAvgPrice(avgPrice);
            dataPoint.setMinPrice(minPrice);
            dataPoint.setMaxPrice(maxPrice);
            dataPoint.setOpeningPrice(openingPrice);
            dataPoint.setHourlyChangePercent(hourlyChangePercent);
            dataPoint.setNumUpdates(random.nextInt(10) + 5);
            dataPoint.setVolume(avgPrice * (1000 + random.nextInt(5000)));
            
            allDataPoints.add(dataPoint);
            current = current.plusHours(1);
        }
    }
}
