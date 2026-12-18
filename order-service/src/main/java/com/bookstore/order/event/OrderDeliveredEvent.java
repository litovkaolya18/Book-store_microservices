package com.bookstore.order.event;

import com.bookstore.order.entity.Order;
import org.springframework.context.ApplicationEvent;

// Событие доставки заказа
public class OrderDeliveredEvent extends ApplicationEvent {

    private final Order order;

    public OrderDeliveredEvent(Object source, Order order) {
        super(source);
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}
