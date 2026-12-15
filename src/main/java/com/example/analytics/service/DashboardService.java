package com.example.analytics.service;

import com.example.analytics.dto.CategoryRevenue;
import com.example.analytics.dto.DashboardStatsDto;
import com.example.analytics.dto.StatusCount;
import com.example.analytics.repository.CustomerRepository;
import com.example.analytics.repository.OrderItemRepository;
import com.example.analytics.repository.OrderRepository;
import com.example.analytics.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DashboardService(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            ProductRepository productRepository,
                            CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    public DashboardStatsDto getStats() {
        long totalOrders = orderRepository.count();
        long totalCustomers = customerRepository.count();
        long totalProducts = productRepository.count();

        BigDecimal totalRevenue = orderItemRepository.sumRevenue();
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }
        BigDecimal averageOrderValue = BigDecimal.ZERO;
        if (totalOrders > 0) {
            averageOrderValue = totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);
        }

        List<StatusCount> ordersByStatus = orderRepository.countOrdersByStatus();
        List<CategoryRevenue> revenueByCategory = orderItemRepository.findRevenueByCategory();
        List<String> categories = productRepository.findAllCategories();
        List<String> countries = customerRepository.findAllCountries();

        return new DashboardStatsDto(
                totalOrders,
                totalCustomers,
                totalProducts,
                totalRevenue,
                averageOrderValue,
                ordersByStatus,
                revenueByCategory,
                categories,
                countries);
    }
}
