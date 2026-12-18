package com.bookstore.order.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Логирование событий жизненного цикла заказа
@Component
public class OrderEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventListener.class);

    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("OrderCreated: order {} for user {}, total {}",
                event.getOrder().getId(),
                event.getOrder().getUserId(),
                event.getOrder().getTotalPrice());
    }

    @EventListener
    public void onOrderPaid(OrderPaidEvent event) {
        log.info("OrderPaid: order {} paid, payment {}",
                event.getOrder().getId(),
                event.getOrder().getPaymentId());
    }

    @EventListener
    public void onOrderDelivered(OrderDeliveredEvent event) {
        log.info("OrderDelivered: order {} delivered",
                event.getOrder().getId());
    }
}
