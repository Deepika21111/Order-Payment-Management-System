package com.opms.dto;

import java.util.List;

public class OrderResponse {

    private Long orderId;
    private Double totalAmount;
    private String status;
    private List<String> items;

    public OrderResponse(Long orderId, Double totalAmount, String status, List<String> items) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = items;
    }

    public Long getOrderId() { return orderId; }
    public Double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public List<String> getItems() { return items; }
}
