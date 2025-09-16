package com.cryptoanalytics.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "crypto_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CryptoAlert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "symbol", nullable = false)
    private String symbol;
    
    @Column(name = "alert_type", nullable = false)
    private String alertType; // price_increase, price_decrease, volume_spike, etc.
    
    @Column(name = "alert_time", nullable = false)
    private Long alertTime; // Unix timestamp in milliseconds
    
    @Column(name = "current_price", nullable = false)
    private Double currentPrice;
    
    @Column(name = "threshold_price")
    private Double thresholdPrice;
    
    @Column(name = "change_percent")
    private Double changePercent;
    
    @Column(name = "message", nullable = false)
    private String message;
    
    @Column(name = "severity", nullable = false)
    private String severity; // low, medium, high, critical
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
