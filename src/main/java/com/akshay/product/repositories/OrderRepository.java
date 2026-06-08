package com.akshay.product.repositories;

import com.akshay.product.model.customerOrder.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
}
