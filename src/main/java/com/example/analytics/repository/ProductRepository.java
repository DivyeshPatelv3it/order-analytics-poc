package com.example.analytics.repository;

import com.example.analytics.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select distinct p.category from Product p order by p.category")
    List<String> findAllCategories();
}
