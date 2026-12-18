package com.bookstore.catalog.service;

import com.bookstore.catalog.client.OrderClient;
import com.bookstore.catalog.dto.OrderInfo;
import com.bookstore.catalog.dto.ReviewRequest;
import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.entity.Review;
import com.bookstore.catalog.repository.ReviewRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private CatalogService catalogService;

    @Mock
    private OrderClient orderClient;

    @InjectMocks
    private ReviewService reviewService;

    private UUID userId;
    private UUID orderId;
    private UUID bookId;
    private ReviewRequest request;

    @BeforeEach
    void setUp() {

        userId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        bookId = UUID.randomUUID();

        request = new ReviewRequest();
        request.setOrderId(orderId);
        request.setBookId(bookId);
        request.setRating(5);
        request.setComment("Great book");
    }

    // Собирает заказ с заданным статусом и книгой
    private OrderInfo orderWithStatus(String status, UUID itemBookId) {

        OrderInfo.OrderItemInfo item = new OrderInfo.OrderItemInfo();
        item.setBookId(itemBookId);
        item.setQuantity(1);

        OrderInfo order = new OrderInfo();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(status);
        order.setItems(List.of(item));

        return order;
    }

    @Test
    @DisplayName("Отзыв на книгу из доставленного заказа создаётся")
    void addReview_DeliveredOrder_CreatesReview() {

        Book book = new Book();

        when(orderClient.getOrder(orderId))
                .thenReturn(orderWithStatus("DELIVERED", bookId));
        when(catalogService.getBook(bookId)).thenReturn(book);
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = reviewService.addReview(userId, request);

        assertEquals(userId, result.getUserId());
        assertEquals(orderId, result.getOrderId());
        assertEquals(5, result.getRating());
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    @DisplayName("Отзыв без доставленного заказа выбрасывает исключение")
    void addReview_OrderNotDelivered_ThrowsException() {

        when(orderClient.getOrder(orderId))
                .thenReturn(orderWithStatus("PAID", bookId));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.addReview(userId, request)
        );

        assertTrue(exception.getMessage().contains("после доставки"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Отзыв по заказу другого пользователя выбрасывает исключение")
    void addReview_OrderOfAnotherUser_ThrowsException() {

        OrderInfo order = orderWithStatus("DELIVERED", bookId);
        order.setUserId(UUID.randomUUID());

        when(orderClient.getOrder(orderId)).thenReturn(order);

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.addReview(userId, request)
        );

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Отзыв на книгу, которой нет в заказе, выбрасывает исключение")
    void addReview_BookNotInOrder_ThrowsException() {

        when(orderClient.getOrder(orderId))
                .thenReturn(orderWithStatus("DELIVERED", UUID.randomUUID()));

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.addReview(userId, request)
        );

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Отзыв при недоступном Order Service выбрасывает исключение")
    void addReview_OrderServiceUnavailable_ThrowsException() {

        when(orderClient.getOrder(orderId)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.addReview(userId, request)
        );

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Редактирование чужого отзыва выбрасывает исключение")
    void updateReview_NotOwner_ThrowsException() {

        UUID reviewId = UUID.randomUUID();

        Review review = new Review();
        review.setUserId(UUID.randomUUID());

        when(reviewRepository.findById(reviewId))
                .thenReturn(Optional.of(review));

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.updateReview(userId, reviewId, 3, "Bad")
        );

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Редактирование с оценкой вне диапазона 1-5 выбрасывает исключение (граница)")
    void updateReview_RatingOutOfRange_ThrowsException() {

        UUID reviewId = UUID.randomUUID();

        Review review = new Review();
        review.setUserId(userId);

        when(reviewRepository.findById(reviewId))
                .thenReturn(Optional.of(review));

        assertThrows(IllegalArgumentException.class,
                () -> reviewService.updateReview(userId, reviewId, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> reviewService.updateReview(userId, reviewId, 6, null));
    }

    @Test
    @DisplayName("Получение несуществующего отзыва выбрасывает исключение")
    void getReview_ReviewNotFound_ThrowsException() {

        UUID reviewId = UUID.randomUUID();

        when(reviewRepository.findById(reviewId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getReview(reviewId)
        );
    }

    @Test
    @DisplayName("Список отзывов по книге без отзывов пуст")
    void listReviewsForBook_NoReviews_ReturnsEmptyList() {

        when(reviewRepository.findByBookId(bookId))
                .thenReturn(List.of());

        List<Review> result = reviewService.listReviewsForBook(bookId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
