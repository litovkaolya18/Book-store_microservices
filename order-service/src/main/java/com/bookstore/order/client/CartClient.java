package com.bookstore.order.client;

import com.bookstore.order.dto.CartInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class CartClient {

    private final RestClient restClient;

    public CartClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.cart-service.url}") String cartServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(cartServiceUrl)
                .build();
    }

    // Получение корзины пользователя
    public CartInfo getCart(UUID userId) {

        try {
            return restClient.get()
                    .uri("/internal/carts/user/{userId}", userId)
                    .retrieve()
                    .body(CartInfo.class);
        } catch (Exception exception) {
            return null;
        }
    }

    // Очистка корзины после оформления заказа
    public void clearCart(UUID userId) {

        try {
            restClient.delete()
                    .uri("/internal/carts/user/{userId}", userId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            // Корзину не удалось очистить - не критично для заказа
        }
    }
}
