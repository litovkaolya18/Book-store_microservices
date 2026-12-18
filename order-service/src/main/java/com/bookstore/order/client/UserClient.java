package com.bookstore.order.client;

import com.bookstore.order.dto.AddressInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.user-service.url}") String userServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(userServiceUrl)
                .build();
    }

    // Проверка существования пользователя
    public boolean userExists(UUID userId) {

        try {
            restClient.get()
                    .uri("/internal/users/{id}", userId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    // Проверка адреса доставки пользователя
    public boolean addressBelongsToUser(UUID userId, UUID addressId) {

        try {
            List<AddressInfo> addresses = restClient.get()
                    .uri("/internal/users/{id}/addresses", userId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return addresses != null && addresses.stream()
                    .anyMatch(address ->
                            addressId.equals(address.getId())
                    );
        } catch (Exception exception) {
            return false;
        }
    }
}
