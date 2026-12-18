package com.bookstore.payment.entity;

// Статусы платежа
public enum PaymentStatus {
    PENDING,     // Ожидает
    COMPLETED,   // Оплачено
    FAILED,      // Неуспешно
    REFUNDED     // Возврат
}
