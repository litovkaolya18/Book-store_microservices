package com.bookstore.catalog.repository;

import com.bookstore.catalog.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID>,
        JpaSpecificationExecutor<Book> {

    // Поиск с блокировкой строки для операций с остатками
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") UUID id);

    // Список книг с фильтрами (только активные)
    @Query("""
            SELECT b FROM Book b
            WHERE b.active = true
              AND (:authorId IS NULL OR b.author.id = :authorId)
              AND (:genreId IS NULL OR b.genre.id = :genreId)
              AND (:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
            """)
    List<Book> searchBooks(
            @Param("authorId") UUID authorId,
            @Param("genreId") UUID genreId,
            @Param("search") String search,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice
    );
}
