package com.bookstore.catalog.dto;

import java.util.List;
import java.util.UUID;

// Данные заказа, получаемые из Order Service
public class OrderInfo {

    private UUID id;
    private UUID userId;
    private String status;
    private List<OrderItemInfo> items;

    public OrderInfo() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderItemInfo> getItems() {
        return items;
    }

    public void setItems(List<OrderItemInfo> items) {
        this.items = items;
    }

    public static class OrderItemInfo {

        private UUID bookId;
        private int quantity;

        public OrderItemInfo() {
        }

        public UUID getBookId() {
            return bookId;
        }

        public void setBookId(UUID bookId) {
            this.bookId = bookId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}
