package com.bookstore.catalog.config;

import com.bookstore.catalog.dto.BookRequest;
import com.bookstore.catalog.entity.Author;
import com.bookstore.catalog.entity.Genre;
import com.bookstore.catalog.repository.AuthorRepository;
import com.bookstore.catalog.repository.GenreRepository;
import com.bookstore.catalog.service.CatalogService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Начальные данные каталога для локальной разработки
@Component
public class DataInitializer implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final CatalogService catalogService;

    public DataInitializer(
            AuthorRepository authorRepository,
            GenreRepository genreRepository,
            CatalogService catalogService
    ) {
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.catalogService = catalogService;
    }

    @Override
    public void run(String... args) {

        if (authorRepository.count() > 0) {
            return;
        }

        Author tolstoy = authorRepository.save(
                new Author("Лев Толстой")
        );
        Author dostoevsky = authorRepository.save(
                new Author("Фёдор Достоевский")
        );

        Genre novel = genreRepository.save(new Genre("Роман"));
        Genre classic = genreRepository.save(new Genre("Классика"));

        catalogService.createBook(bookRequest(
                "Война и мир", tolstoy, novel,
                "Эпопея о судьбах России в эпоху наполеоновских войн",
                "Эксмо", 1869, "1490.00", 10
        ));

        catalogService.createBook(bookRequest(
                "Преступление и наказание", dostoevsky, classic,
                "Роман о преступлении Раскольникова и его искуплении",
                "АСТ", 1866, "990.00", 15
        ));

        catalogService.createBook(bookRequest(
                "Анна Каренина", tolstoy, novel,
                "Роман о трагической любви Анны Карениной",
                "Эксмо", 1878, "1190.00", 7
        ));
    }

    private BookRequest bookRequest(
            String title,
            Author author,
            Genre genre,
            String description,
            String publisher,
            int year,
            String price,
            int quantity
    ) {

        BookRequest request = new BookRequest();
        request.setTitle(title);
        request.setAuthorId(author.getId());
        request.setGenreId(genre.getId());
        request.setDescription(description);
        request.setPublisher(publisher);
        request.setYear(year);
        request.setPrice(new BigDecimal(price));
        request.setTotalQuantity(quantity);

        return request;
    }
}
