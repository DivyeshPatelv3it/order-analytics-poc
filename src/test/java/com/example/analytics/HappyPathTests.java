package com.example.analytics;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class HappyPathTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsProductCatalog() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(500))))
                .andExpect(jsonPath("$[0].sku").exists());
    }

    @Test
    void returnsSingleProductAndNotFound() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").exists());

        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsOrderSummaries() throws Exception {
        mockMvc.perform(get("/api/orders/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1000))))
                .andExpect(jsonPath("$[0].customerName").exists())
                .andExpect(jsonPath("$[0].itemCount").isNumber())
                .andExpect(jsonPath("$[0].total").isNumber());
    }

    @Test
    void returnsProductSalesForEveryProduct() throws Exception {
        mockMvc.perform(get("/api/analytics/product-sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(500))))
                .andExpect(jsonPath("$[1].unitsSold").isNumber());
    }

    @Test
    void returnsDashboardStats() throws Exception {
        mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders").value(greaterThanOrEqualTo(1000)))
                .andExpect(jsonPath("$.totalRevenue").isNumber())
                .andExpect(jsonPath("$.categories", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void returnsMarketDataForProduct() throws Exception {
        mockMvc.perform(get("/api/products/2/market-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(2))
                .andExpect(jsonPath("$.regionalPrices.NA").isNumber())
                .andExpect(jsonPath("$.warehouseStock.EAST").isNumber())
                .andExpect(jsonPath("$.reviewCount").isNumber());
    }

    @Test
    void exportsOrderLinesAsCsv() throws Exception {
        mockMvc.perform(get("/api/reports/orders.csv"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(startsWith("item_id,order_id,customer,product,quantity,unit_price,line_total")));
    }
}
