package com.example.analytics.controller;

import com.example.analytics.dto.OrderSummaryDto;
import com.example.analytics.service.OrderSummaryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderSummaryService orderSummaryService;

    public OrderController(OrderSummaryService orderSummaryService) {
        this.orderSummaryService = orderSummaryService;
    }

    @GetMapping("/summary")
    public List<OrderSummaryDto> getOrderSummaries() {
        return orderSummaryService.getOrderSummaries();
    }
}
