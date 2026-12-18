package com.bookstore.user.dto;

import java.util.UUID;

public class AddressResponse {

    private UUID id;
    private UUID userId;
    private String city;
    private String street;
    private String house;
    private String apartment;
    private String postalCode;

    public AddressResponse(
            UUID id,
            UUID userId,
            String city,
            String street,
            String house,
            String apartment,
            String postalCode
    ) {
        this.id = id;
        this.userId = userId;
        this.city = city;
        this.street = street;
        this.house = house;
        this.apartment = apartment;
        this.postalCode = postalCode;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getHouse() {
        return house;
    }

    public String getApartment() {
        return apartment;
    }

    public String getPostalCode() {
        return postalCode;
    }
}