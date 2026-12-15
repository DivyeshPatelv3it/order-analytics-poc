package com.example.analytics.dto;

import java.math.BigDecimal;

public record ItemReportRow(
        Long itemId,
        Long orderId,
        String customerName,
        String productName,
        Integer quantity,
        BigDecimal unitPrice) {
}
