package com.bookstore.catalog.controller;

import com.bookstore.catalog.dto.BookRequest;
import com.bookstore.catalog.dto.BookResponse;
import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.service.CatalogService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class BookController {

    private final CatalogService catalogService;

    public BookController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Список книг с фильтрами
    @GetMapping("/books")
    public ResponseEntity<List<BookResponse>> listBooks(
            @RequestParam(required = false) UUID author,
            @RequestParam(required = false) UUID genre,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {

        List<BookResponse> books = catalogService
                .listBooks(author, genre, search, minPrice, maxPrice)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(books);
    }

    // Карточка книги
    @GetMapping("/books/{id}")
    public ResponseEntity<BookResponse> getBook(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(catalogService.getBook(id))
        );
    }

    // Добавление книги (админ)
    @PostMapping("/books")
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookRequest request
    ) {

        Book book = catalogService.createBook(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(book));
    }

    // Изменение данных книги (админ)
    @PutMapping("/books/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable UUID id,
            @Valid @RequestBody BookRequest request
    ) {

        return ResponseEntity.ok(
                toResponse(catalogService.updateBook(id, request))
        );
    }

    // Включение/отключение книги в каталоге (админ)
    @PatchMapping("/books/{id}/active")
    public ResponseEntity<BookResponse> setBookActive(
            @PathVariable UUID id,
            @RequestBody Map<String, Boolean> body
    ) {

        boolean active = body.getOrDefault("active", true);

        return ResponseEntity.ok(
                toResponse(catalogService.setBookActive(id, active))
        );
    }

    // Преобразование Book в BookResponse
    private BookResponse toResponse(Book book) {

        return new BookResponse(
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
    }
}
