package com.opms.dto;

public class PaymentResponse {

    private Long paymentId;
    private Long orderId;
    private String status;
    private Double amount;

    public PaymentResponse(Long paymentId, Long orderId, String status, Double amount) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
    }

    public Long getPaymentId() { return paymentId; }
    public Long getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public Double getAmount() { return amount; }
}
