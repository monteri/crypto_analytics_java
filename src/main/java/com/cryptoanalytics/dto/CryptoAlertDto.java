package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CryptoAlertDto {
    private String symbol;
    private String alertType;
    private Long alertTime;
    private Double currentPrice;
    private Double thresholdPrice;
    private Double changePercent;
    private String message;
    private String severity;
    private Boolean isRead;
    private Long consumedAt; // Timestamp when consumed by API
}
