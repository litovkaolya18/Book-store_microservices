package com.bookstore.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentResponse {

    private UUID id;
    private UUID orderId;
    private String status;
    private BigDecimal amount;
    private String method;
    private String transactionId;
    private LocalDateTime createdAt;

    public PaymentResponse(
            UUID id,
            UUID orderId,
            String status,
            BigDecimal amount,
            String method,
            String transactionId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.method = method;
        this.transactionId = transactionId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
