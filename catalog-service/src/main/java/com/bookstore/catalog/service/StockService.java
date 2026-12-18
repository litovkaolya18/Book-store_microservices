package com.bookstore.catalog.service;

import com.bookstore.catalog.entity.Book;
import com.bookstore.catalog.repository.BookRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StockService {

    private final BookRepository bookRepository;

    public StockService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Резервирование книги при создании заказа
    @Transactional
    public Book reserveStock(UUID bookId, int quantity) {

        Book book = getBookForUpdate(bookId);

        if (!book.isActive()) {
            throw new IllegalArgumentException(
                    "Книга снята с продажи: " + bookId
            );
        }

        if (book.getAvailableQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Недостаточно книг на складе. Доступно: "
                            + book.getAvailableQuantity()
            );
        }

        book.setReservedQuantity(
                book.getReservedQuantity() + quantity
        );

        return bookRepository.save(book);
    }

    // Снятие резерва при отмене/неуспешной оплате
    @Transactional
    public Book releaseStock(UUID bookId, int quantity) {

        Book book = getBookForUpdate(bookId);

        book.setReservedQuantity(
                Math.max(0, book.getReservedQuantity() - quantity)
        );

        return bookRepository.save(book);
    }

    // Списание остатка после успешной оплаты
    @Transactional
    public Book decreaseStock(UUID bookId, int quantity) {

        Book book = getBookForUpdate(bookId);

        book.setReservedQuantity(
                Math.max(0, book.getReservedQuantity() - quantity)
        );
        book.setTotalQuantity(
                Math.max(0, book.getTotalQuantity() - quantity)
        );

        return bookRepository.save(book);
    }

    // Возврат книги на склад при отмене оплаченного заказа
    @Transactional
    public Book increaseStock(UUID bookId, int quantity) {

        Book book = getBookForUpdate(bookId);

        book.setTotalQuantity(book.getTotalQuantity() + quantity);

        return bookRepository.save(book);
    }

    // Поиск книги с блокировкой строки
    private Book getBookForUpdate(UUID bookId) {
        return bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Книга не найдена: " + bookId
                        )
                );
    }
}
