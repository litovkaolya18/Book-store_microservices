package com.bookstore.cart.service;

import com.bookstore.cart.client.CatalogClient;
import com.bookstore.cart.dto.BookInfo;
import com.bookstore.cart.entity.Cart;
import com.bookstore.cart.entity.CartItem;
import com.bookstore.cart.repository.CartRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CatalogClient catalogClient;

    public CartService(
            CartRepository cartRepository,
            CatalogClient catalogClient
    ) {
        this.cartRepository = cartRepository;
        this.catalogClient = catalogClient;
    }

    // Создание корзины для пользователя
    @Transactional
    public Cart getOrCreateCart(UUID userId) {

        return cartRepository.findByUserId(userId)
                .orElseGet(() ->
                        cartRepository.save(new Cart(userId))
                );
    }

    // Получение содержимого корзины
    @Transactional(readOnly = true)
    public Cart getCart(UUID userId) {
        return getOrCreateCart(userId);
    }

    // Добавление книги в корзину
    @Transactional
    public CartItem addItem(UUID userId, UUID bookId, int quantity) {

        checkBook(bookId, quantity);

        Cart cart = getOrCreateCart(userId);

        // Если книга уже в корзине - увеличиваем количество
        CartItem item = cart.getItems().stream()
                .filter(existing ->
                        existing.getBookId().equals(bookId)
                )
                .findFirst()
                .orElse(null);

        if (item != null) {
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            item = new CartItem(cart, bookId, quantity);
            cart.addItem(item);
        }

        cartRepository.save(cart);

        return item;
    }

    // Изменение количества книги
    @Transactional
    public CartItem updateItemQuantity(
            UUID userId,
            UUID itemId,
            int quantity
    ) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = findItem(cart, itemId);

        checkBook(item.getBookId(), quantity);

        item.setQuantity(quantity);

        cartRepository.save(cart);

        return item;
    }

    // Удаление позиции из корзины
    @Transactional
    public void removeItem(UUID userId, UUID itemId) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = findItem(cart, itemId);

        cart.removeItem(item);

        cartRepository.save(cart);
    }

    // Очистка корзины
    @Transactional
    public void clearCart(UUID userId) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems().clear();

        cartRepository.save(cart);
    }

    // Поиск позиции в корзине пользователя
    private CartItem findItem(Cart cart, UUID itemId) {

        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Позиция не найдена в корзине: " + itemId
                        )
                );
    }

    // Проверка книги через Catalog Service
    private void checkBook(UUID bookId, int quantity) {

        BookInfo book = catalogClient.getBook(bookId);

        if (book == null) {
            throw new IllegalArgumentException(
                    "Книга не найдена: " + bookId
            );
        }

        if (!book.isActive()) {
            throw new IllegalArgumentException(
                    "Книга снята с продажи: " + book.getTitle()
            );
        }

        if (book.getAvailableQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Недостаточно книг на складе. Доступно: "
                            + book.getAvailableQuantity()
            );
        }
    }
}
