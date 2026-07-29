package com.akshay.product.repositories.orders;

import com.akshay.product.model.customerOrder.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
}
