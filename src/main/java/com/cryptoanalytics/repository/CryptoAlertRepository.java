package com.cryptoanalytics.repository;

import com.cryptoanalytics.model.CryptoAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CryptoAlertRepository extends JpaRepository<CryptoAlert, Long> {
    
    List<CryptoAlert> findByOrderByAlertTimeDesc();
    
    @Query("SELECT a FROM CryptoAlert a ORDER BY a.alertTime DESC")
    List<CryptoAlert> findLatestAlerts();
    
    @Query("SELECT a FROM CryptoAlert a WHERE a.isRead = false ORDER BY a.alertTime DESC")
    List<CryptoAlert> findUnreadAlerts();
}
