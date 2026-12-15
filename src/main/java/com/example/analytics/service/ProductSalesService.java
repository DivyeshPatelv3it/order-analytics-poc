package com.example.analytics.service;

import com.example.analytics.dto.ItemSale;
import com.example.analytics.dto.ProductSalesDto;
import com.example.analytics.model.Product;
import com.example.analytics.repository.OrderItemRepository;
import com.example.analytics.repository.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductSalesService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductSalesService(ProductRepository productRepository, OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductSalesDto> getProductSales() {
        List<Product> products = productRepository.findAll();
        List<ItemSale> sales = orderItemRepository.findAllItemSales();

        List<ProductSalesDto> result = new ArrayList<>();
        for (Product product : products) {
            long unitsSold = 0;
            int orderLines = 0;
            for (ItemSale sale : sales) {
                if (sale.productId().equals(product.getId())) {
                    unitsSold += sale.quantity();
                    orderLines++;
                }
            }
            result.add(new ProductSalesDto(product.getId(), product.getSku(), product.getName(), unitsSold, orderLines));
        }
        return result;
    }
}
