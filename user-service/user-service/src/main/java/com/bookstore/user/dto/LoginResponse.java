
package com.bookstore.user.dto;

import java.util.UUID;

public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private UUID id;
    private String fullName;
    private String email;
    private String phone;

    public LoginResponse(
            String accessToken,
            UUID id,
            String fullName,
            String email,
            String phone
    ) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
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
