package com.bookstore.cart.controller;

import com.bookstore.cart.dto.CartItemResponse;
import com.bookstore.cart.dto.CartResponse;
import com.bookstore.cart.entity.Cart;
import com.bookstore.cart.service.CartService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

// Внутренние эндпоинты для других микросервисов
@RestController
@RequestMapping("/internal/carts")
public class InternalCartController {

    private final CartService cartService;

    public InternalCartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Корзина пользователя для Order Service
    @GetMapping("/user/{userId}")
    public ResponseEntity<CartResponse> getCartByUser(
            @PathVariable UUID userId
    ) {

        Cart cart = cartService.getCart(userId);

        CartResponse response = new CartResponse(
                cart.getId(),
                cart.getUserId(),
                cart.getItems().stream()
                        .map(item -> new CartItemResponse(
                                item.getId(),
                                item.getBookId(),
                                null,
                                item.getQuantity(),
                                BigDecimal.ZERO
                        ))
                        .toList()
        );

        return ResponseEntity.ok(response);
    }

    // Очистка корзины после оформления заказа
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> clearCartByUser(
            @PathVariable UUID userId
    ) {

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }
}
