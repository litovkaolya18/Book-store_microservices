package com.bookstore.catalog.client;

import com.bookstore.catalog.dto.OrderInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class OrderClient {

    private final RestClient restClient;

    public OrderClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.order-service.url}") String orderServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(orderServiceUrl)
                .build();
    }

    // Получение данных заказа из Order Service
    public OrderInfo getOrder(UUID orderId) {

        try {
            return restClient.get()
                    .uri("/internal/orders/{id}", orderId)
                    .retrieve()
                    .body(OrderInfo.class);
        } catch (Exception exception) {
            return null;
        }
    }
}
