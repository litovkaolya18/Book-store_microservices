package com.bookstore.catalog.service;

import com.bookstore.catalog.client.OrderClient;
import com.bookstore.catalog.dto.OrderInfo;
import com.bookstore.catalog.dto.ReviewRequest;
import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.entity.Review;
import com.bookstore.catalog.repository.ReviewRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CatalogService catalogService;
    private final OrderClient orderClient;

    public ReviewService(
            ReviewRepository reviewRepository,
            CatalogService catalogService,
            OrderClient orderClient
    ) {
        this.reviewRepository = reviewRepository;
        this.catalogService = catalogService;
        this.orderClient = orderClient;
    }

    // Создание отзыва после доставки заказа
    @Transactional
    public Review addReview(UUID userId, ReviewRequest request) {

        if (!canUserReviewBook(
                userId, request.getOrderId(), request.getBookId()
        )) {
            throw new IllegalArgumentException(
                    "Отзыв можно оставить только после доставки заказа"
            );
        }

        Book book = catalogService.getBook(request.getBookId());

        Review review = new Review();
        review.setUserId(userId);
        review.setOrderId(request.getOrderId());
        review.setBook(book);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }

    // Редактирование отзыва
    @Transactional
    public Review updateReview(
            UUID userId,
            UUID reviewId,
            Integer rating,
            String comment
    ) {

        Review review = getOwnReview(userId, reviewId);

        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException(
                        "Оценка от 1 до 5"
                );
            }
            review.setRating(rating);
        }

        if (comment != null) {
            review.setComment(comment);
        }

        return reviewRepository.save(review);
    }

    // Удаление отзыва
    @Transactional
    public void deleteReview(UUID userId, UUID reviewId) {

        Review review = getOwnReview(userId, reviewId);

        reviewRepository.delete(review);
    }

    // Получение конкретного отзыва
    public Review getReview(UUID reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Отзыв не найден: " + reviewId
                        )
                );
    }

    // Список отзывов по книге
    public List<Review> listReviewsForBook(UUID bookId) {
        return reviewRepository.findByBookId(bookId);
    }

    // Список отзывов пользователя
    public List<Review> listUserReviews(UUID userId) {
        return reviewRepository.findByUserId(userId);
    }

    // Проверка возможности оставить отзыв
    public boolean canUserReviewBook(
            UUID userId,
            UUID orderId,
            UUID bookId
    ) {

        OrderInfo order = orderClient.getOrder(orderId);

        if (order == null || !userId.equals(order.getUserId())) {
            return false;
        }

        if (!"DELIVERED".equals(order.getStatus())) {
            return false;
        }

        return order.getItems().stream()
                .anyMatch(item -> bookId.equals(item.getBookId()));
    }

    // Поиск отзыва, принадлежащего пользователю
    private Review getOwnReview(UUID userId, UUID reviewId) {

        Review review = getReview(reviewId);

        if (!userId.equals(review.getUserId())) {
            throw new IllegalArgumentException(
                    "Можно изменять только свои отзывы"
            );
        }

        return review;
    }
}
