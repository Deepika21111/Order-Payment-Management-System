package com.opms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {

    @NotNull
    private Long orderId;

    @NotNull
    @Min(1)
    private Double amount;

    @NotBlank
    private String method; // CARD / UPI / NET_BANKING

    @NotBlank
    private String idempotencyKey;

    public Long getOrderId() { return orderId; }
    public Double getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getIdempotencyKey() { return idempotencyKey; }

    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setMethod(String method) { this.method = method; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}
