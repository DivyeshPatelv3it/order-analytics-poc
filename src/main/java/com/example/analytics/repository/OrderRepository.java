package com.example.analytics.repository;

import com.example.analytics.dto.StatusCount;
import com.example.analytics.model.CustomerOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    @Query("select new com.example.analytics.dto.StatusCount(o.status, count(o)) "
            + "from CustomerOrder o group by o.status")
    List<StatusCount> countOrdersByStatus();
}
