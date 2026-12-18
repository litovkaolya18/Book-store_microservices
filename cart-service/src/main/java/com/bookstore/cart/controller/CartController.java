package com.bookstore.cart.controller;

import com.bookstore.cart.client.CatalogClient;
import com.bookstore.cart.dto.BookInfo;
import com.bookstore.cart.dto.CartItemRequest;
import com.bookstore.cart.dto.CartItemResponse;
import com.bookstore.cart.dto.CartResponse;
import com.bookstore.cart.entity.Cart;
import com.bookstore.cart.entity.CartItem;
import com.bookstore.cart.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final CatalogClient catalogClient;

    public CartController(
            CartService cartService,
            CatalogClient catalogClient
    ) {
        this.cartService = cartService;
        this.catalogClient = catalogClient;
    }

    // Получение корзины пользователя
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Cart cart = cartService.getCart(userId);

        return ResponseEntity.ok(toResponse(cart));
    }

    // Добавление книги в корзину
    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CartItemRequest request
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        CartItem item = cartService.addItem(
                userId,
                request.getBookId(),
                request.getQuantity()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(item));
    }

    // Изменение количества книги
    @PutMapping("/items/{id}")
    public ResponseEntity<CartItemResponse> updateItemQuantity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody Map<String, Integer> body
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Integer quantity = body.get("quantity");

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "Количество должно быть не меньше 1"
            );
        }

        CartItem item = cartService.updateItemQuantity(
                userId, id, quantity
        );

        return ResponseEntity.ok(toResponse(item));
    }

    // Удаление позиции из корзины
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        cartService.removeItem(userId, id);

        return ResponseEntity.noContent().build();
    }

    // Очистка корзины
    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }

    // Преобразование Cart в CartResponse
    private CartResponse toResponse(Cart cart) {

        List<CartItemResponse> items = cart.getItems()
                .stream()
                .map(this::toResponse)
                .toList();

        return new CartResponse(cart.getId(), cart.getUserId(), items);
    }

    // Преобразование CartItem в CartItemResponse
    private CartItemResponse toResponse(CartItem item) {

        BookInfo book = catalogClient.getBook(item.getBookId());

        String title = book != null ? book.getTitle() : "Неизвестная книга";
        BigDecimal price = book != null
                ? book.getPrice()
                : BigDecimal.ZERO;

        return new CartItemResponse(
                item.getId(),
                item.getBookId(),
                title,
                item.getQuantity(),
                price
        );
    }
}
