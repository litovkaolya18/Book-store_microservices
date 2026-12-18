package com.bookstore.user.dto;

import java.util.UUID;

public class UserResponse {

    private UUID id;
    private String fullName;
    private String email;
    private String phone;

    public UserResponse(
            UUID id,
            String fullName,
            String email,
            String phone
    ) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}