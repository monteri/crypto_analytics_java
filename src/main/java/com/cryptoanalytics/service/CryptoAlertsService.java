package com.cryptoanalytics.service;

import com.cryptoanalytics.dto.AlertsResponseDto;
import com.cryptoanalytics.dto.CryptoAlertDto;
import com.cryptoanalytics.model.CryptoAlert;
import com.cryptoanalytics.repository.CryptoAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoAlertsService {
    
    private final CryptoAlertRepository repository;
    
    public AlertsResponseDto getAlerts(Integer limit) {
        long startTime = System.currentTimeMillis();
        
        int actualLimit = Math.min(Math.max(limit != null ? limit : 2, 1), 200);
        
        List<CryptoAlert> alerts = repository.findLatestAlerts();
        
        List<CryptoAlertDto> alertDtos = alerts.stream()
                .limit(actualLimit)
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        long processingTime = System.currentTimeMillis() - startTime;
        
        return new AlertsResponseDto(
                true,
                alertDtos,
                alertDtos.size(),
                System.currentTimeMillis(),
                (double) processingTime
        );
    }
    
    private CryptoAlertDto convertToDto(CryptoAlert entity) {
        return new CryptoAlertDto(
                entity.getSymbol(),
                entity.getAlertType(),
                entity.getAlertTime(),
                entity.getCurrentPrice(),
                entity.getThresholdPrice(),
                entity.getChangePercent(),
                entity.getMessage(),
                entity.getSeverity(),
                entity.getIsRead(),
                System.currentTimeMillis() // consumed_at timestamp
        );
    }
}
