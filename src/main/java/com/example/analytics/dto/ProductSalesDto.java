package com.example.analytics.dto;

public record ProductSalesDto(Long productId, String sku, String name, long unitsSold, int orderLines) {
}
