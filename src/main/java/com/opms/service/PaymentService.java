package com.opms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opms.dto.PaymentRequest;
import com.opms.dto.PaymentResponse;
import com.opms.entity.*;
import com.opms.exception.ResourceNotFoundException;
import com.opms.repository.OrderRepository;
import com.opms.repository.PaymentRepository;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(OrderRepository orderRepository,
                          PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse pay(PaymentRequest req) {

        // Idempotency- If same key then return same payment
        Payment existingByKey = paymentRepository.findByIdempotencyKey(req.getIdempotencyKey()).orElse(null);
        if (existingByKey != null) {
            return toResponse(existingByKey);
        }

        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + req.getOrderId()));

        // If order already PAID, return existing payment (no new payment)
        if (order.getStatus() == OrderStatus.PAID) {
            Payment existingForOrder = paymentRepository.findByOrderId(order.getId())
                    .orElseThrow(() -> new RuntimeException("Order is PAID but payment record not found"));
            return toResponse(existingForOrder);
        }

        //Ensure payment amount matches order amount
        if (Math.abs(order.getTotalAmount() - req.getAmount()) > 0.0001) {
            throw new RuntimeException("Payment amount mismatch with order total");
        }

        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(req.getMethod().toUpperCase());
        } catch (Exception e) {
            throw new RuntimeException("Invalid payment method. Use CARD/UPI/NET_BANKING");
        }

        // Create payment record (PENDING)
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(req.getAmount());
        payment.setIdempotencyKey(req.getIdempotencyKey());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        // Simulate success 
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setUpdatedAt(LocalDateTime.now());
        payment = paymentRepository.save(payment);

        // Update order status
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getOrder().getId(),
                p.getStatus().name(),
                p.getAmount()
        );
    }
}
