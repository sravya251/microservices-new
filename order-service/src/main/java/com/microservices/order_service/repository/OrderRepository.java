package com.microservices.order_service.repository;

import java.util.List;

import com.microservices.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByCustomerId(String customerId);
}
