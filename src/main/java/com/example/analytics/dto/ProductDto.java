package com.example.analytics.dto;

import com.example.analytics.model.Product;
import java.math.BigDecimal;

public record ProductDto(Long id, String sku, String name, String category, BigDecimal price, Integer stock) {

    public static ProductDto from(Product product) {
        return new ProductDto(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock());
    }
}
