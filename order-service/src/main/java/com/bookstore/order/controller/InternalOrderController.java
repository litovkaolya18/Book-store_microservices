package com.bookstore.order.controller;

import com.bookstore.order.dto.OrderItemResponse;
import com.bookstore.order.dto.OrderResponse;
import com.bookstore.order.entity.Order;
import com.bookstore.order.service.OrderService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// Внутренние эндпоинты для других микросервисов
@RestController
@RequestMapping("/internal/orders")
public class InternalOrderController {

    private final OrderService orderService;

    public InternalOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Данные заказа для Catalog Service (проверка отзывов)
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable UUID id
    ) {

        Order order = orderService.getOrder(id);

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getBookId(),
                        item.getQuantity(),
                        item.getPrice()
                ))
                .toList();

        OrderResponse response = new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getAddressId(),
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getTotalPrice(),
                order.getDeliveryMethod().name(),
                order.getPaymentId(),
                items
        );

        return ResponseEntity.ok(response);
    }

    // Проверка возможности оставить отзыв
    @GetMapping("/can-review")
    public ResponseEntity<Map<String, Boolean>> canUserReviewBook(
            @RequestParam UUID userId,
            @RequestParam UUID bookId
    ) {

        boolean canReview = orderService.canUserReviewBook(
                userId, bookId
        );

        return ResponseEntity.ok(Map.of("canReview", canReview));
    }
}
