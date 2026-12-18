package com.bookstore.catalog.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ReviewResponse {

    private UUID id;
    private UUID userId;
    private UUID orderId;
    private UUID bookId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewResponse(
            UUID id,
            UUID userId,
            UUID orderId,
            UUID bookId,
            int rating,
            String comment,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.userId = userId;
        this.orderId = orderId;
        this.bookId = bookId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
