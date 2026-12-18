package com.bookstore.cart.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CartResponse {

    private UUID id;
    private UUID userId;
    private List<CartItemResponse> items;
    private BigDecimal totalPrice;

    public CartResponse(
            UUID id,
            UUID userId,
            List<CartItemResponse> items
    ) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.totalPrice = items.stream()
                .map(item -> item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
