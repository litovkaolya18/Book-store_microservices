package com.bookstore.order.client;

import com.bookstore.order.dto.BookInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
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

    // Проверка книги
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

    // Резервирование книги при создании заказа
    public void reserveStock(UUID bookId, int quantity) {

        postStockOperation(bookId, "reserve", quantity);
    }

    // Снятие резерва при отмене/неуспешной оплате
    public void releaseStock(UUID bookId, int quantity) {

        postStockOperation(bookId, "release", quantity);
    }

    // Списание остатка после успешной оплаты
    public void decreaseStock(UUID bookId, int quantity) {

        postStockOperation(bookId, "decrease", quantity);
    }

    // Возврат книги на склад при отмене оплаченного заказа
    public void increaseStock(UUID bookId, int quantity) {

        postStockOperation(bookId, "increase", quantity);
    }

    // Вызов операции с остатками в Catalog Service
    private void postStockOperation(
            UUID bookId,
            String operation,
            int quantity
    ) {

        restClient.post()
                .uri("/internal/books/{id}/{operation}", bookId, operation)
                .body(Map.of("quantity", quantity))
                .retrieve()
                .toBodilessEntity();
    }
}
