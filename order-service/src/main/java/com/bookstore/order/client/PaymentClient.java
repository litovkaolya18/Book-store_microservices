package com.bookstore.order.client;

import com.bookstore.order.dto.PaymentInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.payment-service.url}") String paymentServiceUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(paymentServiceUrl)
                .build();
    }

    // Создание платежа для заказа
    public PaymentInfo createPayment(UUID orderId, BigDecimal amount) {

        return restClient.post()
                .uri("/internal/payments")
                .body(Map.of(
                        "orderId", orderId,
                        "amount", amount
                ))
                .retrieve()
                .body(PaymentInfo.class);
    }

    // Обработка платежа
    public PaymentInfo processPayment(UUID paymentId, boolean simulateFailure) {

        return restClient.post()
                .uri("/internal/payments/{id}/process", paymentId)
                .body(Map.of("simulateFailure", simulateFailure))
                .retrieve()
                .body(PaymentInfo.class);
    }

    // Возврат платежа
    public PaymentInfo refundPayment(UUID paymentId) {

        return restClient.post()
                .uri("/internal/payments/{id}/refund", paymentId)
                .retrieve()
                .body(PaymentInfo.class);
    }
}
