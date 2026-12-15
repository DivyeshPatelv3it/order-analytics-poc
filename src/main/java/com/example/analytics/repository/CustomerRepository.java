package com.example.analytics.repository;

import com.example.analytics.model.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("select distinct c.country from Customer c order by c.country")
    List<String> findAllCountries();
}
