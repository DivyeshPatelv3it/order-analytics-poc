package com.example.analytics.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsDto(
        long totalOrders,
        long totalCustomers,
        long totalProducts,
        BigDecimal totalRevenue,
        BigDecimal averageOrderValue,
        List<StatusCount> ordersByStatus,
        List<CategoryRevenue> revenueByCategory,
        List<String> categories,
        List<String> countries) {
}
