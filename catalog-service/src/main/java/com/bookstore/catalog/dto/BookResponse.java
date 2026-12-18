package com.bookstore.catalog.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class BookResponse {

    private UUID id;
    private String title;
    private UUID authorId;
    private String authorName;
    private UUID genreId;
    private String genreName;
    private String description;
    private String publisher;
    private Integer year;
    private BigDecimal price;
    private int totalQuantity;
    private int reservedQuantity;
    private int availableQuantity;
    private boolean active;

    public BookResponse(
            UUID id,
            String title,
            UUID authorId,
            String authorName,
            UUID genreId,
            String genreName,
            String description,
            String publisher,
            Integer year,
            BigDecimal price,
            int totalQuantity,
            int reservedQuantity,
            boolean active
    ) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.authorName = authorName;
        this.genreId = genreId;
        this.genreName = genreName;
        this.description = description;
        this.publisher = publisher;
        this.year = year;
        this.price = price;
        this.totalQuantity = totalQuantity;
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = totalQuantity - reservedQuantity;
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public UUID getGenreId() {
        return genreId;
    }

    public String getGenreName() {
        return genreName;
    }

    public String getDescription() {
        return description;
    }

    public String getPublisher() {
        return publisher;
    }

    public Integer getYear() {
        return year;
    }

    public BigDecimal getPrice() {
        return price;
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

    public boolean isActive() {
        return active;
    }
}
