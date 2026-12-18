package com.bookstore.order.controller;

import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderItemResponse;
import com.bookstore.order.dto.OrderResponse;
import com.bookstore.order.entity.Order;
import com.bookstore.order.entity.OrderStatus;
import com.bookstore.order.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Создание заказа из корзины
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequest request
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Order order = orderService.createOrder(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(order));
    }

    // Список заказов пользователя
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> listUserOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        List<OrderResponse> orders = orderService
                .listUserOrders(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(orders);
    }

    // Заказ по ID
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(orderService.getOrder(id))
        );
    }

    // Оплата заказа
    @PostMapping("/orders/{id}/pay")
    public ResponseEntity<OrderResponse> payOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Boolean> body
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        boolean simulateFailure = body != null
                && body.getOrDefault("simulateFailure", false);

        Order order = orderService.payOrder(
                userId, id, simulateFailure
        );

        return ResponseEntity.ok(toResponse(order));
    }

    // Отмена заказа
    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Order order = orderService.cancelOrder(userId, id);

        return ResponseEntity.ok(toResponse(order));
    }

    // Изменение статуса заказа
    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body
    ) {

        OrderStatus status = OrderStatus.valueOf(body.get("status"));

        Order order = orderService.updateOrderStatus(id, status);

        return ResponseEntity.ok(toResponse(order));
    }

    // Преобразование Order в OrderResponse
    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getBookId(),
                        item.getQuantity(),
                        item.getPrice()
                ))
                .toList();

        return new OrderResponse(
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
    }
}
