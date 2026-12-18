package com.bookstore.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

// Данные книги, получаемые из Catalog Service
public class BookInfo {

    private UUID id;
    private String title;
    private BigDecimal price;
    private int availableQuantity;
    private boolean active;

    public BookInfo() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
