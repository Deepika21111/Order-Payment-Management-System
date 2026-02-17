package com.opms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.opms.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
