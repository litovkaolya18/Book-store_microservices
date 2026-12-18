package com.bookstore.order.service;

import com.bookstore.order.client.CartClient;
import com.bookstore.order.client.CatalogClient;
import com.bookstore.order.client.PaymentClient;
import com.bookstore.order.client.UserClient;
import com.bookstore.order.dto.BookInfo;
import com.bookstore.order.dto.CartInfo;
import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.PaymentInfo;
import com.bookstore.order.entity.Order;
import com.bookstore.order.entity.OrderItem;
import com.bookstore.order.entity.OrderStatus;
import com.bookstore.order.event.OrderCreatedEvent;
import com.bookstore.order.event.OrderDeliveredEvent;
import com.bookstore.order.event.OrderPaidEvent;
import com.bookstore.order.repository.OrderRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final CartClient cartClient;
    private final CatalogClient catalogClient;
    private final PaymentClient paymentClient;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(
            OrderRepository orderRepository,
            UserClient userClient,
            CartClient cartClient,
            CatalogClient catalogClient,
            PaymentClient paymentClient,
            ApplicationEventPublisher eventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.cartClient = cartClient;
        this.catalogClient = catalogClient;
        this.paymentClient = paymentClient;
        this.eventPublisher = eventPublisher;
    }

    // Создание заказа из корзины
    @Transactional
    public Order createOrder(UUID userId, CreateOrderRequest request) {

        // Проверка пользователя и адреса через User Service
        if (!userClient.userExists(userId)) {
            throw new IllegalArgumentException(
                    "Пользователь не найден: " + userId
            );
        }

        if (!userClient.addressBelongsToUser(
                userId, request.getAddressId()
        )) {
            throw new IllegalArgumentException(
                    "Адрес доставки не найден у пользователя"
            );
        }

        // Получение корзины через Cart Service
        CartInfo cart = cartClient.getCart(userId);

        if (cart == null || cart.getItems() == null
                || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Корзина пуста"
            );
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setAddressId(request.getAddressId());
        order.setDeliveryMethod(request.getDeliveryMethod());

        // Резервирование книг и расчёт итоговой суммы
        List<UUID> reservedBooks = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        try {
            for (CartInfo.CartItemInfo cartItem : cart.getItems()) {

                BookInfo book = catalogClient.getBook(
                        cartItem.getBookId()
                );

                if (book == null) {
                    throw new IllegalArgumentException(
                            "Книга не найдена: " + cartItem.getBookId()
                    );
                }

                // Резервирование через Catalog Service
                catalogClient.reserveStock(
                        book.getId(), cartItem.getQuantity()
                );
                reservedBooks.add(book.getId());

                // Цена на момент заказа
                OrderItem orderItem = new OrderItem(
                        order,
                        book.getId(),
                        cartItem.getQuantity(),
                        book.getPrice()
                );
                order.addItem(orderItem);

                totalPrice = totalPrice.add(
                        book.getPrice().multiply(
                                BigDecimal.valueOf(cartItem.getQuantity())
                        )
                );
            }
        } catch (RuntimeException exception) {
            // При ошибке снимаем уже сделанные резервы
            for (int i = 0; i < reservedBooks.size(); i++) {
                UUID bookId = reservedBooks.get(i);
                int quantity = order.getItems().get(i).getQuantity();
                try {
                    catalogClient.releaseStock(bookId, quantity);
                } catch (RuntimeException ignored) {
                }
            }
            throw exception;
        }

        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);

        // Очистка корзины после оформления заказа
        cartClient.clearCart(userId);

        // Событие OrderCreated
        eventPublisher.publishEvent(
                new OrderCreatedEvent(this, savedOrder)
        );

        return savedOrder;
    }

    // Получение информации о заказе
    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Заказ не найден: " + orderId
                        )
                );
    }

    // Список заказов пользователя
    @Transactional(readOnly = true)
    public List<Order> listUserOrders(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    // Изменение статуса заказа
    @Transactional
    public Order updateOrderStatus(UUID orderId, OrderStatus status) {

        Order order = getOrder(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Заказ отменён, изменение статуса невозможно"
            );
        }

        order.setStatus(status);

        Order savedOrder = orderRepository.save(order);

        if (status == OrderStatus.DELIVERED) {
            // Событие OrderDelivered
            eventPublisher.publishEvent(
                    new OrderDeliveredEvent(this, savedOrder)
            );
        }

        return savedOrder;
    }

    // Оплата заказа через Payment Service
    @Transactional
    public Order payOrder(UUID userId, UUID orderId, boolean simulateFailure) {

        Order order = getOwnOrder(userId, orderId);

        if (order.getStatus() != OrderStatus.NEW) {
            throw new IllegalArgumentException(
                    "Оплатить можно только новый заказ"
            );
        }

        // Создание платежа
        PaymentInfo payment = paymentClient.createPayment(
                order.getId(), order.getTotalPrice()
        );

        // Обработка платежа
        payment = paymentClient.processPayment(
                payment.getId(), simulateFailure
        );

        order.setPaymentId(payment.getId());

        if ("COMPLETED".equals(payment.getStatus())) {
            // Списание остатков после успешной оплаты
            for (OrderItem item : order.getItems()) {
                catalogClient.decreaseStock(
                        item.getBookId(), item.getQuantity()
                );
            }

            //смена статуса
            order.setStatus(OrderStatus.PAID);

            Order savedOrder = orderRepository.save(order);

            // Событие OrderPaid
            eventPublisher.publishEvent(
                    new OrderPaidEvent(this, savedOrder)
            );

            return savedOrder;
        }

        // Если оплата не прошла - резерв снимается
        releaseAllStock(order);

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

    // Отмена заказа
    @Transactional
    public Order cancelOrder(UUID userId, UUID orderId) {

        Order order = getOwnOrder(userId, orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Заказ уже отменён"
            );
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Доставленный заказ отменить нельзя"
            );
        }

        boolean paid = order.getStatus() != OrderStatus.NEW;

        if (paid) {
            // Оплаченный заказ: возврат книг на склад и возврат платежа
            for (OrderItem item : order.getItems()) {
                catalogClient.increaseStock(
                        item.getBookId(), item.getQuantity()
                );
            }

            if (order.getPaymentId() != null) {
                paymentClient.refundPayment(order.getPaymentId());
            }
        } else {
            // Неоплаченный заказ: снятие резерва
            releaseAllStock(order);
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

    // Привязка платежа к заказу
    @Transactional
    public Order attachPayment(UUID orderId, UUID paymentId) {

        Order order = getOrder(orderId);

        order.setPaymentId(paymentId);

        return orderRepository.save(order);
    }

    // Проверка возможности оставить отзыв
    // (есть доставленный заказ пользователя с этой книгой)
    @Transactional(readOnly = true)
    public boolean canUserReviewBook(UUID userId, UUID bookId) {

        return orderRepository.findByUserId(userId).stream()
                .filter(order ->
                        order.getStatus() == OrderStatus.DELIVERED
                )
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item -> bookId.equals(item.getBookId()));
    }

    // Поиск заказа, принадлежащего пользователю
    private Order getOwnOrder(UUID userId, UUID orderId) {

        Order order = getOrder(orderId);

        if (!userId.equals(order.getUserId())) {
            throw new IllegalArgumentException(
                    "Заказ принадлежит другому пользователю"
            );
        }

        return order;
    }

    // Снятие резерва по всем позициям заказа
    private void releaseAllStock(Order order) {

        for (OrderItem item : order.getItems()) {
            try {
                catalogClient.releaseStock(
                        item.getBookId(), item.getQuantity()
                );
            } catch (RuntimeException ignored) {
            }
        }
    }
}
