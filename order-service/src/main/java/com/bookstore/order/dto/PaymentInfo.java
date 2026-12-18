package com.bookstore.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

// Данные платежа, получаемые из Payment Service
public class PaymentInfo {

    private UUID id;
    private UUID orderId;
    private String status;
    private BigDecimal amount;

    public PaymentInfo() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
