package com.example.analytics.dto;

import java.math.BigDecimal;
import java.util.Map;

public record MarketDataDto(
        Long productId,
        String name,
        Map<String, BigDecimal> regionalPrices,
        Map<String, Integer> warehouseStock,
        BigDecimal averageRating,
        int reviewCount) {
}
