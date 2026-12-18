package com.bookstore.cart.client;

import com.bookstore.cart.dto.BookInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.catalog-service.url}") String catalogServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(catalogServiceUrl)
                .build();
    }

    // Проверка актуальности книги в Catalog Service
    public BookInfo getBook(UUID bookId) {

        try {
            return restClient.get()
                    .uri("/internal/books/{id}", bookId)
                    .retrieve()
                    .body(BookInfo.class);
        } catch (Exception exception) {
            return null;
        }
    }
}
