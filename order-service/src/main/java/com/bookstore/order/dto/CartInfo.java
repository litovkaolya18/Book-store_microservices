package com.bookstore.order.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Данные корзины, получаемые из Cart Service
public class CartInfo {

    private UUID id;
    private UUID userId;
    private List<CartItemInfo> items;

    public CartInfo() {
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

    public List<CartItemInfo> getItems() {
        return items;
    }

    public void setItems(List<CartItemInfo> items) {
        this.items = items;
    }

    public static class CartItemInfo {

        private UUID id;
        private UUID bookId;
        private int quantity;

        public CartItemInfo() {
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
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
