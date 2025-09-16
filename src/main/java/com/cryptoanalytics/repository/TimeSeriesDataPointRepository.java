package com.cryptoanalytics.repository;

import com.cryptoanalytics.model.TimeSeriesDataPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeSeriesDataPointRepository extends JpaRepository<TimeSeriesDataPoint, Long> {
    
    List<TimeSeriesDataPoint> findBySymbolAndPeriodTypeOrderByTimestampDesc(String symbol, String periodType);
    
    @Query("SELECT t FROM TimeSeriesDataPoint t WHERE t.symbol = :symbol AND t.periodType = :periodType ORDER BY t.timestamp DESC")
    List<TimeSeriesDataPoint> findLatestBySymbolAndPeriodType(@Param("symbol") String symbol, @Param("periodType") String periodType);
    
    @Query("SELECT t FROM TimeSeriesDataPoint t WHERE t.symbol = :symbol AND t.periodType = 'daily' ORDER BY t.timestamp DESC")
    List<TimeSeriesDataPoint> findLatestDailyBySymbol(@Param("symbol") String symbol);
    
    @Query("SELECT DISTINCT t.symbol FROM TimeSeriesDataPoint t WHERE t.periodType = 'daily'")
    List<String> findDistinctSymbols();
    
    @Query("SELECT t FROM TimeSeriesDataPoint t WHERE t.periodType = 'daily' AND t.symbol IN :symbols ORDER BY t.symbol, t.timestamp DESC")
    List<TimeSeriesDataPoint> findLatestDailyForSymbols(@Param("symbols") List<String> symbols);
}
