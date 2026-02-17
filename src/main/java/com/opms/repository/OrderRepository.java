package com.opms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.opms.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
