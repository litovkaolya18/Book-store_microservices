package com.bookstore.catalog.dto;

import jakarta.validation.constraints.NotBlank;

public class NameRequest {

    @NotBlank(message = "Название обязательно")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
