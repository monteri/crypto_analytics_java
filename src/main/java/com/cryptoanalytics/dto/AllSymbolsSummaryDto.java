package com.cryptoanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllSymbolsSummaryDto {
    private List<SymbolSummaryDto> symbols; // List of summary data for all symbols
}
