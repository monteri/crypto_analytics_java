package com.cryptoanalytics.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "time_series_data_points")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeSeriesDataPoint {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "symbol", nullable = false)
    private String symbol;
    
    @Column(name = "period_type", nullable = false)
    private String periodType; // hourly, daily, monthly
    
    @Column(name = "timestamp", nullable = false)
    private Long timestamp; // Unix timestamp in milliseconds
    
    @Column(name = "period", nullable = false)
    private String period; // Formatted period string (YYYY-MM-DD, YYYY-MM, or YYYY-MM-DD HH:00)
    
    @Column(name = "price", nullable = false)
    private Double price; // Latest price for the period
    
    @Column(name = "avg_price", nullable = false)
    private Double avgPrice; // Average price for the period
    
    @Column(name = "min_price", nullable = false)
    private Double minPrice; // Minimum price for the period
    
    @Column(name = "max_price", nullable = false)
    private Double maxPrice; // Maximum price for the period
    
    @Column(name = "opening_price", nullable = false)
    private Double openingPrice; // Opening price for the period
    
    @Column(name = "daily_change_percent")
    private Double dailyChangePercent; // Daily change percentage
    
    @Column(name = "monthly_change_percent")
    private Double monthlyChangePercent; // Monthly change percentage
    
    @Column(name = "hourly_change_percent")
    private Double hourlyChangePercent; // Hourly change percentage
    
    @Column(name = "num_updates", nullable = false)
    private Integer numUpdates; // Number of price updates in the period
    
    @Column(name = "volume", nullable = false)
    private Double volume; // Simulated trading volume
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
