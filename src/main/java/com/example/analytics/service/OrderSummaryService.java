package com.example.analytics.service;

import com.example.analytics.dto.OrderSummaryDto;
import com.example.analytics.model.CustomerOrder;
import com.example.analytics.model.OrderItem;
import com.example.analytics.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderSummaryService {

    private final OrderRepository orderRepository;

    public OrderSummaryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrderSummaries() {
        List<CustomerOrder> orders = orderRepository.findAll();
        List<OrderSummaryDto> summaries = new ArrayList<>();
        for (CustomerOrder order : orders) {
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : order.getItems()) {
                BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                total = total.add(lineTotal);
            }
            summaries.add(new OrderSummaryDto(
                    order.getId(),
                    order.getCustomer().getName(),
                    order.getOrderDate(),
                    order.getStatus(),
                    order.getItems().size(),
                    total));
        }
        return summaries;
    }
}
