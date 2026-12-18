package com.bookstore.catalog.controller;

import com.bookstore.catalog.dto.ReviewRequest;
import com.bookstore.catalog.dto.ReviewResponse;
import com.bookstore.catalog.entity.Review;
import com.bookstore.catalog.service.ReviewService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Создание отзыва
    @PostMapping("/reviews")
    public ResponseEntity<ReviewResponse> addReview(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ReviewRequest request
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Review review = reviewService.addReview(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(review));
    }

    // Редактирование отзыва
    @PutMapping("/reviews/{id}")
    public ResponseEntity<ReviewResponse> updateReview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody Map<String, Object> body
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        Integer rating = body.get("rating") != null
                ? ((Number) body.get("rating")).intValue()
                : null;
        String comment = (String) body.get("comment");

        Review review = reviewService.updateReview(
                userId, id, rating, comment
        );

        return ResponseEntity.ok(toResponse(review));
    }

    // Удаление отзыва
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        reviewService.deleteReview(userId, id);

        return ResponseEntity.noContent().build();
    }

    // Получение конкретного отзыва
    @GetMapping("/reviews/{id}")
    public ResponseEntity<ReviewResponse> getReview(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(reviewService.getReview(id))
        );
    }

    // Список отзывов по книге
    @GetMapping("/reviews/book/{bookId}")
    public ResponseEntity<List<ReviewResponse>> listReviewsForBook(
            @PathVariable UUID bookId
    ) {

        List<ReviewResponse> reviews = reviewService
                .listReviewsForBook(bookId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(reviews);
    }

    // Список отзывов пользователя
    @GetMapping("/reviews/user/{userId}")
    public ResponseEntity<List<ReviewResponse>> listUserReviews(
            @PathVariable UUID userId
    ) {

        List<ReviewResponse> reviews = reviewService
                .listUserReviews(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(reviews);
    }

    // Проверка возможности оставить отзыв
    @GetMapping("/reviews/can-review")
    public ResponseEntity<Map<String, Boolean>> canReview(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam UUID orderId,
            @RequestParam UUID bookId
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        boolean canReview = reviewService.canUserReviewBook(
                userId, orderId, bookId
        );

        return ResponseEntity.ok(Map.of("canReview", canReview));
    }

    // Преобразование Review в ReviewResponse
    private ReviewResponse toResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getUserId(),
                review.getOrderId(),
                review.getBook().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
