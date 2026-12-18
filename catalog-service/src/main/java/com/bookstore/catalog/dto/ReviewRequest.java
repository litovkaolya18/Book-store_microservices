package com.bookstore.catalog.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public class ReviewRequest {

    @NotNull(message = "Заказ обязателен")
    private UUID orderId;

    @NotNull(message = "Книга обязательна")
    private UUID bookId;

    @NotNull(message = "Оценка обязательна")
    @Min(value = 1, message = "Оценка от 1 до 5")
    @Max(value = 5, message = "Оценка от 1 до 5")
    private Integer rating;

    private String comment;

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
