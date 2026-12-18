package com.bookstore.order.entity;

// Статусы заказа
public enum OrderStatus {
    NEW,           // Новый
    PAID,          // Оплачен
    PROCESSING,    // Обрабатывается
    SHIPPED,       // Отправлен
    IN_TRANSIT,    // В пути
    DELIVERED,     // Доставлен
    CANCELLED      // Отменен
}
