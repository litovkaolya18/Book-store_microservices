package com.bookstore.order.dto;

import com.bookstore.order.entity.DeliveryMethod;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class CreateOrderRequest {

    @NotNull(message = "Адрес доставки обязателен")
    private UUID addressId;

    @NotNull(message = "Способ доставки обязателен")
    private DeliveryMethod deliveryMethod;

    public UUID getAddressId() {
        return addressId;
    }

    public void setAddressId(UUID addressId) {
        this.addressId = addressId;
    }

    public DeliveryMethod getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(DeliveryMethod deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }
}
