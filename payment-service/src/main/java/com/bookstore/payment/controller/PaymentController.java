package com.bookstore.payment.controller;

import com.bookstore.payment.dto.PaymentRequest;
import com.bookstore.payment.dto.PaymentResponse;
import com.bookstore.payment.entity.Payment;
import com.bookstore.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

// Эндпоинты платежей (внешние и для других микросервисов)
@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Создание платёжной операции
    @PostMapping({"/payments", "/internal/payments"})
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request
    ) {

        Payment payment = paymentService.createPayment(
                request.getOrderId(),
                request.getAmount()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(payment));
    }

    // Обработка платежа (имитация платёжного провайдера)
    @PostMapping({"/payments/{id}/process", "/internal/payments/{id}/process"})
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Boolean> body
    ) {

        boolean simulateFailure = body != null
                && body.getOrDefault("simulateFailure", false);

        Payment payment = paymentService.processPayment(
                id, simulateFailure
        );

        return ResponseEntity.ok(toResponse(payment));
    }

    // Получение статуса платежа
    @GetMapping({"/payments/{id}", "/internal/payments/{id}"})
    public ResponseEntity<PaymentResponse> getPaymentStatus(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(paymentService.getPayment(id))
        );
    }

    // Возврат платежа
    @PostMapping({"/payments/{id}/refund", "/internal/payments/{id}/refund"})
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(paymentService.refundPayment(id))
        );
    }

    // Преобразование Payment в PaymentResponse
    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getStatus().name(),
                payment.getAmount(),
                payment.getMethod().name(),
                payment.getTransactionId(),
                payment.getCreatedAt()
        );
    }
}
