package com.bookstore.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItemResponse {

    private UUID id;
    private UUID bookId;
    private int quantity;
    private BigDecimal price;

    public OrderItemResponse(
            UUID id,
            UUID bookId,
            int quantity,
            BigDecimal price
    ) {
        this.id = id;
        this.bookId = bookId;
        this.quantity = quantity;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public UUID getBookId() {
        return bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
