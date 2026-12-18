package com.bookstore.catalog.dto;

import java.util.UUID;

public class StockResponse {

    private UUID bookId;
    private int totalQuantity;
    private int reservedQuantity;
    private int availableQuantity;

    public StockResponse(
            UUID bookId,
            int totalQuantity,
            int reservedQuantity
    ) {
        this.bookId = bookId;
        this.totalQuantity = totalQuantity;
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = totalQuantity - reservedQuantity;
    }

    public UUID getBookId() {
        return bookId;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
