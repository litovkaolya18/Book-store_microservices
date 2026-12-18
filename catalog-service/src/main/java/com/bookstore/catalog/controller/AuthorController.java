package com.bookstore.catalog.controller;

import com.bookstore.catalog.dto.NameRequest;
import com.bookstore.catalog.dto.NameResponse;
import com.bookstore.catalog.entity.Author;
import com.bookstore.catalog.service.CatalogService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    private final CatalogService catalogService;

    public AuthorController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Список авторов
    @GetMapping
    public ResponseEntity<List<NameResponse>> listAuthors() {

        List<NameResponse> authors = catalogService
                .listAuthors()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(authors);
    }

    // Информация об авторе
    @GetMapping("/{id}")
    public ResponseEntity<NameResponse> getAuthor(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                toResponse(catalogService.getAuthor(id))
        );
    }

    // Добавление автора (админ)
    @PostMapping
    public ResponseEntity<NameResponse> createAuthor(
            @Valid @RequestBody NameRequest request
    ) {

        Author author = catalogService.createAuthor(request.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(author));
    }

    private NameResponse toResponse(Author author) {
        return new NameResponse(author.getId(), author.getName());
    }
}
