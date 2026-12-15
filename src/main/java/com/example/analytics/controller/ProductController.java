package com.example.analytics.controller;

import com.example.analytics.dto.MarketDataDto;
import com.example.analytics.dto.ProductDto;
import com.example.analytics.service.MarketDataService;
import com.example.analytics.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final MarketDataService marketDataService;

    public ProductController(ProductService productService, MarketDataService marketDataService) {
        this.productService = productService;
        this.marketDataService = marketDataService;
    }

    @GetMapping
    public List<ProductDto> listProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductDto getProduct(@PathVariable("id") Long id) {
        return productService.getProduct(id);
    }

    @GetMapping("/{id}/market-data")
    public MarketDataDto getMarketData(@PathVariable("id") Long id) {
        return marketDataService.getMarketData(id);
    }
}
