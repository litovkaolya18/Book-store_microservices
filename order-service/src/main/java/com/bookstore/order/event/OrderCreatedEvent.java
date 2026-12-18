package com.bookstore.order.event;

import com.bookstore.order.entity.Order;
import org.springframework.context.ApplicationEvent;

// Событие создания заказа
public class OrderCreatedEvent extends ApplicationEvent {

    private final Order order;

    public OrderCreatedEvent(Object source, Order order) {
        super(source);
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}
