package com.example.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderSummaryDto(
        Long orderId,
        String customerName,
        LocalDate orderDate,
        String status,
        int itemCount,
        BigDecimal total) {
}
