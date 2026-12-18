package com.bookstore.catalog.dto;

import java.util.UUID;

public class NameResponse {

    private UUID id;
    private String name;

    public NameResponse(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
