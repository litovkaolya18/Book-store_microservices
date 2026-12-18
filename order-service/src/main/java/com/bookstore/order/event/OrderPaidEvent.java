package com.bookstore.order.event;

import com.bookstore.order.entity.Order;
import org.springframework.context.ApplicationEvent;

// Событие оплаты заказа
public class OrderPaidEvent extends ApplicationEvent {

    private final Order order;

    public OrderPaidEvent(Object source, Order order) {
        super(source);
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}
