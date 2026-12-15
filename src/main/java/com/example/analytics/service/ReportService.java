package com.example.analytics.service;

import com.example.analytics.dto.ItemReportRow;
import com.example.analytics.repository.OrderItemRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final OrderItemRepository orderItemRepository;

    public ReportService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public String buildOrderLinesCsv() {
        List<ItemReportRow> rows = orderItemRepository.findItemReportRows();

        String csv = "item_id,order_id,customer,product,quantity,unit_price,line_total\n";
        for (ItemReportRow row : rows) {
            BigDecimal lineTotal = row.unitPrice().multiply(BigDecimal.valueOf(row.quantity()));
            csv += row.itemId() + "," + row.orderId() + "," + escape(row.customerName()) + ","
                    + escape(row.productName()) + "," + row.quantity() + "," + row.unitPrice() + ","
                    + lineTotal + "\n";
        }
        return csv;
    }

    private String escape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
