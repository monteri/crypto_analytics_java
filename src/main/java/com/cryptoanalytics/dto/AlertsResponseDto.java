package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertsResponseDto {
    private Boolean success;
    private List<CryptoAlertDto> data;
    private Integer count;
    private Long timestamp;
    private Double processingTimeMs;
}
