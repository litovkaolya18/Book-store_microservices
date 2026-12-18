package com.bookstore.catalog.controller;

import com.bookstore.catalog.dto.BookResponse;
import com.bookstore.catalog.dto.StockResponse;
import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.service.CatalogService;
import com.bookstore.catalog.service.StockService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

// Внутренние эндпоинты для других микросервисов
@RestController
@RequestMapping("/internal/books")
public class InternalBookController {

    private final CatalogService catalogService;
    private final StockService stockService;

    public InternalBookController(
            CatalogService catalogService,
            StockService stockService
    ) {
        this.catalogService = catalogService;
        this.stockService = stockService;
    }

    // Данные книги
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(
            @PathVariable UUID id
    ) {

        Book book = catalogService.getBook(id);

        BookResponse response = new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor().getId(),
                book.getAuthor().getName(),
                book.getGenre().getId(),
                book.getGenre().getName(),
                book.getDescription(),
                book.getPublisher(),
                book.getYear(),
                book.getPrice(),
                book.getTotalQuantity(),
                book.getReservedQuantity(),
                book.isActive()
        );

        return ResponseEntity.ok(response);
    }

    // Текущий остаток книги
    @GetMapping("/{id}/stock")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable UUID id
    ) {

        Book book = catalogService.getBook(id);

        return ResponseEntity.ok(new StockResponse(
                book.getId(),
                book.getTotalQuantity(),
                book.getReservedQuantity()
        ));
    }

    // Резервирование книги при создании заказа
    @PostMapping("/{id}/reserve")
    public ResponseEntity<StockResponse> reserveStock(
            @PathVariable UUID id,
            @RequestBody Map<String, Integer> body
    ) {

        int quantity = body.getOrDefault("quantity", 1);

        Book book = stockService.reserveStock(id, quantity);

        return ResponseEntity.ok(new StockResponse(
                book.getId(),
                book.getTotalQuantity(),
                book.getReservedQuantity()
        ));
    }

    // Снятие резерва при отмене/неуспешной оплате
    @PostMapping("/{id}/release")
    public ResponseEntity<StockResponse> releaseStock(
            @PathVariable UUID id,
            @RequestBody Map<String, Integer> body
    ) {

        int quantity = body.getOrDefault("quantity", 1);

        Book book = stockService.releaseStock(id, quantity);

        return ResponseEntity.ok(new StockResponse(
                book.getId(),
                book.getTotalQuantity(),
                book.getReservedQuantity()
        ));
    }

    // Списание остатка после успешной оплаты
    @PostMapping("/{id}/decrease")
    public ResponseEntity<StockResponse> decreaseStock(
            @PathVariable UUID id,
            @RequestBody Map<String, Integer> body
    ) {

        int quantity = body.getOrDefault("quantity", 1);

        Book book = stockService.decreaseStock(id, quantity);

        return ResponseEntity.ok(new StockResponse(
                book.getId(),
                book.getTotalQuantity(),
                book.getReservedQuantity()
        ));
    }

    // Возврат книги на склад при отмене оплаченного заказа
    @PostMapping("/{id}/increase")
    public ResponseEntity<StockResponse> increaseStock(
            @PathVariable UUID id,
            @RequestBody Map<String, Integer> body
    ) {

        int quantity = body.getOrDefault("quantity", 1);

        Book book = stockService.increaseStock(id, quantity);

        return ResponseEntity.ok(new StockResponse(
                book.getId(),
                book.getTotalQuantity(),
                book.getReservedQuantity()
        ));
    }
}
