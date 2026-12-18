package com.bookstore.catalog.service;

import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.repository.BookRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private StockService stockService;

    private UUID bookId;
    private Book book;

    @BeforeEach
    void setUp() {

        bookId = UUID.randomUUID();

        book = new Book();
        book.setTitle("Test Book");
        book.setPrice(new BigDecimal("100.00"));
        book.setTotalQuantity(10);
        book.setReservedQuantity(0);
        book.setActive(true);
    }

    // ==================== reserveStock ====================

    @Test
    @DisplayName("Резервирование доступной книги увеличивает резерв")
    void reserveStock_BookAvailable_ReservesQuantity() {

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.reserveStock(bookId, 3);

        assertEquals(3, result.getReservedQuantity());
        assertEquals(7, result.getAvailableQuantity());
        verify(bookRepository).save(book);
    }

    @Test
    @DisplayName("Резервирование ровно всего доступного остатка (граница)")
    void reserveStock_ExactAvailableQuantity_ReservesAll() {

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.reserveStock(bookId, 10);

        assertEquals(10, result.getReservedQuantity());
        assertEquals(0, result.getAvailableQuantity());
    }

    @Test
    @DisplayName("Резервирование сверх остатка выбрасывает исключение")
    void reserveStock_InsufficientQuantity_ThrowsException() {

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> stockService.reserveStock(bookId, 11)
        );

        assertTrue(exception.getMessage().contains("Недостаточно"));
        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("Резервирование несуществующей книги выбрасывает исключение")
    void reserveStock_BookNotFound_ThrowsException() {

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.reserveStock(bookId, 1)
        );

        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("Резервирование снятой с продажи книги выбрасывает исключение")
    void reserveStock_InactiveBook_ThrowsException() {

        book.setActive(false);

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> stockService.reserveStock(bookId, 1)
        );

        assertTrue(exception.getMessage().contains("снята с продажи"));
        verify(bookRepository, never()).save(any());
    }

    // ==================== releaseStock ====================

    @Test
    @DisplayName("Снятие резерва уменьшает зарезервированное количество")
    void releaseStock_ReservedBook_ReleasesQuantity() {

        book.setReservedQuantity(5);

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.releaseStock(bookId, 2);

        assertEquals(3, result.getReservedQuantity());
    }

    @Test
    @DisplayName("Снятие резерва больше зарезервированного обнуляет резерв (граница)")
    void releaseStock_MoreThanReserved_ResetsToZero() {

        book.setReservedQuantity(2);

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.releaseStock(bookId, 10);

        assertEquals(0, result.getReservedQuantity());
        // Общий остаток при снятии резерва не меняется
        assertEquals(10, result.getTotalQuantity());
    }

    // ==================== decreaseStock ====================

    @Test
    @DisplayName("Списание после оплаты уменьшает и остаток, и резерв")
    void decreaseStock_ReservedBook_DecreasesTotalAndReserved() {

        book.setReservedQuantity(4);

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.decreaseStock(bookId, 4);

        assertEquals(6, result.getTotalQuantity());
        assertEquals(0, result.getReservedQuantity());
    }

    // ==================== increaseStock ====================

    @Test
    @DisplayName("Возврат книги на склад увеличивает остаток")
    void increaseStock_CancelledPaidOrder_IncreasesTotal() {

        book.setTotalQuantity(6);

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = stockService.increaseStock(bookId, 4);

        assertEquals(10, result.getTotalQuantity());
    }

    @Test
    @DisplayName("Операции с несуществующей книгой выбрасывают исключение")
    void stockOperations_BookNotFound_ThrowException() {

        when(bookRepository.findByIdForUpdate(bookId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> stockService.releaseStock(bookId, 1));
        assertThrows(IllegalArgumentException.class,
                () -> stockService.decreaseStock(bookId, 1));
        assertThrows(IllegalArgumentException.class,
                () -> stockService.increaseStock(bookId, 1));

        verify(bookRepository, never()).save(any());
    }
}
