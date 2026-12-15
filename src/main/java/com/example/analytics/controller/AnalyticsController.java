package com.example.analytics.controller;

import com.example.analytics.dto.ProductSalesDto;
import com.example.analytics.service.ProductSalesService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ProductSalesService productSalesService;

    public AnalyticsController(ProductSalesService productSalesService) {
        this.productSalesService = productSalesService;
    }

    @GetMapping("/product-sales")
    public List<ProductSalesDto> getProductSales() {
        return productSalesService.getProductSales();
    }
}
