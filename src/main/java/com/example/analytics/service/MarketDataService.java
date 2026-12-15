package com.example.analytics.service;

import com.example.analytics.dto.MarketDataDto;
import com.example.analytics.model.Product;
import com.example.analytics.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarketDataService {

    private static final long DOWNSTREAM_LATENCY_MS = 200;
    private static final List<String> REGIONS = List.of("NA", "EU", "APAC", "LATAM");
    private static final List<String> WAREHOUSES = List.of("EAST", "WEST", "CENTRAL");
    private static final int REVIEW_SAMPLE_SIZE = 8;

    private final ProductRepository productRepository;

    public MarketDataService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public MarketDataDto getMarketData(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + productId));

        Map<String, BigDecimal> regionalPrices = fetchRegionalPrices(product);
        Map<String, Integer> warehouseStock = fetchWarehouseStock(product);
        BigDecimal[] reviewStats = fetchReviewStats(product);

        return new MarketDataDto(
                product.getId(),
                product.getName(),
                regionalPrices,
                warehouseStock,
                reviewStats[0],
                reviewStats[1].intValue());
    }

    private Map<String, BigDecimal> fetchRegionalPrices(Product product) {
        pause(DOWNSTREAM_LATENCY_MS);
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        int index = 0;
        for (String region : REGIONS) {
            ObjectMapper mapper = new ObjectMapper();
            BigDecimal regionalPrice = product.getPrice()
                    .multiply(BigDecimal.valueOf(1.0 + 0.05 * index))
                    .setScale(2, RoundingMode.HALF_UP);
            String payload = toJson(mapper, Map.of("region", region, "price", regionalPrice));
            JsonNode node = parse(mapper, payload);
            prices.put(node.get("region").asText(), node.get("price").decimalValue().setScale(2, RoundingMode.HALF_UP));
            index++;
        }
        return prices;
    }

    private Map<String, Integer> fetchWarehouseStock(Product product) {
        pause(DOWNSTREAM_LATENCY_MS);
        Map<String, Integer> stock = new LinkedHashMap<>();
        int index = 1;
        for (String warehouse : WAREHOUSES) {
            ObjectMapper mapper = new ObjectMapper();
            int units = product.getStock() / WAREHOUSES.size() + index;
            String payload = toJson(mapper, Map.of("warehouse", warehouse, "units", units));
            JsonNode node = parse(mapper, payload);
            stock.put(node.get("warehouse").asText(), node.get("units").asInt());
            index++;
        }
        return stock;
    }

    private BigDecimal[] fetchReviewStats(Product product) {
        pause(DOWNSTREAM_LATENCY_MS);
        double ratingSum = 0;
        for (int i = 0; i < REVIEW_SAMPLE_SIZE; i++) {
            ObjectMapper mapper = new ObjectMapper();
            int stars = 3 + (int) ((product.getId() + i) % 3);
            String payload = toJson(mapper, Map.of("reviewId", i, "stars", stars));
            JsonNode node = parse(mapper, payload);
            ratingSum += node.get("stars").asDouble();
        }
        BigDecimal average = BigDecimal.valueOf(ratingSum / REVIEW_SAMPLE_SIZE).setScale(2, RoundingMode.HALF_UP);
        return new BigDecimal[] {average, BigDecimal.valueOf(REVIEW_SAMPLE_SIZE)};
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for downstream service", e);
        }
    }

    private String toJson(ObjectMapper mapper, Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize downstream payload", e);
        }
    }

    private JsonNode parse(ObjectMapper mapper, String json) {
        try {
            return mapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to parse downstream payload", e);
        }
    }
}
