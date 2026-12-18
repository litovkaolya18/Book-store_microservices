package com.bookstore.catalog.controller;

import com.bookstore.catalog.dto.NameRequest;
import com.bookstore.catalog.dto.NameResponse;
import com.bookstore.catalog.entity.Genre;
import com.bookstore.catalog.service.CatalogService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/genres")
public class GenreController {

    private final CatalogService catalogService;

    public GenreController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Список жанров
    @GetMapping
    public ResponseEntity<List<NameResponse>> listGenres() {

        List<NameResponse> genres = catalogService
                .listGenres()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(genres);
    }

    // Добавление жанра (админ)
    @PostMapping
    public ResponseEntity<NameResponse> createGenre(
            @Valid @RequestBody NameRequest request
    ) {

        Genre genre = catalogService.createGenre(request.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(genre));
    }

    private NameResponse toResponse(Genre genre) {
        return new NameResponse(genre.getId(), genre.getName());
    }
}
