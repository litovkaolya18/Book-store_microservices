package com.bookstore.payment.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentRequest {

    @NotNull(message = "Заказ обязателен")
    private UUID orderId;

    @NotNull(message = "Сумма обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Сумма должна быть больше нуля")
    private BigDecimal amount;

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
