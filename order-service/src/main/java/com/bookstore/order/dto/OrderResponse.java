package com.bookstore.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderResponse {

    private UUID id;
    private UUID userId;
    private UUID addressId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal totalPrice;
    private String deliveryMethod;
    private UUID paymentId;
    private List<OrderItemResponse> items;

    public OrderResponse(
            UUID id,
            UUID userId,
            UUID addressId,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            BigDecimal totalPrice,
            String deliveryMethod,
            UUID paymentId,
            List<OrderItemResponse> items
    ) {
        this.id = id;
        this.userId = userId;
        this.addressId = addressId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.totalPrice = totalPrice;
        this.deliveryMethod = deliveryMethod;
        this.paymentId = paymentId;
        this.items = items;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getAddressId() {
        return addressId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
