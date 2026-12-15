package com.example.analytics.repository;

import com.example.analytics.dto.CategoryRevenue;
import com.example.analytics.dto.ItemReportRow;
import com.example.analytics.dto.ItemSale;
import com.example.analytics.model.OrderItem;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("select new com.example.analytics.dto.ItemSale(i.product.id, i.quantity) from OrderItem i")
    List<ItemSale> findAllItemSales();

    @Query("select sum(i.quantity * i.unitPrice) from OrderItem i")
    BigDecimal sumRevenue();

    @Query("select new com.example.analytics.dto.CategoryRevenue(p.category, sum(i.quantity * i.unitPrice)) "
            + "from OrderItem i join i.product p group by p.category")
    List<CategoryRevenue> findRevenueByCategory();

    @Query("select new com.example.analytics.dto.ItemReportRow(i.id, o.id, c.name, p.name, i.quantity, i.unitPrice) "
            + "from OrderItem i join i.salesOrder o join o.customer c join i.product p order by i.id")
    List<ItemReportRow> findItemReportRows();
}
