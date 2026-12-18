package com.bookstore.catalog.service;

import com.bookstore.catalog.dto.BookRequest;
import com.bookstore.catalog.entity.Author;
import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.entity.Genre;
import com.bookstore.catalog.repository.AuthorRepository;
import com.bookstore.catalog.repository.BookRepository;
import com.bookstore.catalog.repository.GenreRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class CatalogService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public CatalogService(
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            GenreRepository genreRepository
    ) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    // Список книг с фильтрами
    public List<Book> listBooks(
            UUID authorId,
            UUID genreId,
            String search,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        return bookRepository.searchBooks(
                authorId, genreId, search, minPrice, maxPrice
        );
    }

    // Получение книги по ID
    public Book getBook(UUID id) {
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Книга не найдена: " + id
                        )
                );
    }

    // Список авторов
    public List<Author> listAuthors() {
        return authorRepository.findAll();
    }

    // Получение автора по ID
    public Author getAuthor(UUID id) {
        return authorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Автор не найден: " + id
                        )
                );
    }

    // Список жанров
    public List<Genre> listGenres() {
        return genreRepository.findAll();
    }

    // Добавление автора
    public Author createAuthor(String name) {
        return authorRepository.save(new Author(name));
    }

    // Добавление жанра
    public Genre createGenre(String name) {
        return genreRepository.save(new Genre(name));
    }

    // Добавление книги (админ)
    @Transactional
    public Book createBook(BookRequest request) {

        Author author = getAuthor(request.getAuthorId());
        Genre genre = getGenre(request.getGenreId());

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(author);
        book.setGenre(genre);
        book.setDescription(request.getDescription());
        book.setPublisher(request.getPublisher());
        book.setYear(request.getYear());
        book.setPrice(request.getPrice());
        book.setTotalQuantity(request.getTotalQuantity());
        book.setReservedQuantity(0);
        book.setActive(true);

        return bookRepository.save(book);
    }

    // Изменение данных книги (админ)
    @Transactional
    public Book updateBook(UUID id, BookRequest request) {

        Book book = getBook(id);

        book.setTitle(request.getTitle());
        book.setAuthor(getAuthor(request.getAuthorId()));
        book.setGenre(getGenre(request.getGenreId()));
        book.setDescription(request.getDescription());
        book.setPublisher(request.getPublisher());
        book.setYear(request.getYear());
        book.setPrice(request.getPrice());
        book.setTotalQuantity(request.getTotalQuantity());

        return bookRepository.save(book);
    }

    // Включение/отключение книги в каталоге
    @Transactional
    public Book setBookActive(UUID id, boolean active) {

        Book book = getBook(id);
        book.setActive(active);

        return bookRepository.save(book);
    }

    // Получение жанра по ID
    private Genre getGenre(UUID id) {
        return genreRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Жанр не найден: " + id
                        )
                );
    }
}
