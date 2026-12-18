package com.bookstore.cart.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public class CartItemRequest {

    @NotNull(message = "Книга обязательна")
    private UUID bookId;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество должно быть не меньше 1")
    private Integer quantity;

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
