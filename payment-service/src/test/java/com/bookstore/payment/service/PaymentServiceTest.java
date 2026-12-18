package com.bookstore.payment.service;

import com.bookstore.payment.entity.Payment;
import com.bookstore.payment.entity.PaymentStatus;
import com.bookstore.payment.repository.PaymentRepository;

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
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private UUID paymentId;
    private UUID orderId;
    private Payment pendingPayment;

    @BeforeEach
    void setUp() {

        paymentId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        pendingPayment = new Payment(orderId, new BigDecimal("2980.00"));
    }

    // ==================== createPayment ====================

    @Test
    @DisplayName("Создание платежа возвращает платёж в статусе PENDING")
    void createPayment_ValidData_ReturnsPendingPayment() {

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.createPayment(
                orderId, new BigDecimal("100.00")
        );

        assertEquals(orderId, result.getOrderId());
        assertEquals(PaymentStatus.PENDING, result.getStatus());
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        assertNull(result.getTransactionId());
        verify(paymentRepository).save(any(Payment.class));
    }

    // ==================== processPayment ====================

    @Test
    @DisplayName("Успешная обработка переводит платёж в COMPLETED с ID транзакции")
    void processPayment_PendingPayment_CompletesPayment() {

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(paymentId, false);

        assertEquals(PaymentStatus.COMPLETED, result.getStatus());
        assertNotNull(result.getTransactionId());
        assertTrue(result.getTransactionId().startsWith("txn-"));
    }

    @Test
    @DisplayName("Неуспешная обработка переводит платёж в FAILED без транзакции")
    void processPayment_SimulateFailure_MarksPaymentFailed() {

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(paymentId, true);

        assertEquals(PaymentStatus.FAILED, result.getStatus());
        assertNull(result.getTransactionId());
    }

    @Test
    @DisplayName("Повторная обработка платежа выбрасывает исключение")
    void processPayment_AlreadyCompleted_ThrowsException() {

        pendingPayment.setStatus(PaymentStatus.COMPLETED);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(paymentId, false)
        );

        assertTrue(exception.getMessage().contains("уже обработан"));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Обработка несуществующего платежа выбрасывает исключение")
    void processPayment_PaymentNotFound_ThrowsException() {

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(paymentId, false)
        );

        verify(paymentRepository, never()).save(any());
    }

    // ==================== getPayment ====================

    @Test
    @DisplayName("Получение несуществующего платежа выбрасывает исключение")
    void getPayment_PaymentNotFound_ThrowsException() {

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.getPayment(paymentId)
        );
    }

    // ==================== refundPayment ====================

    @Test
    @DisplayName("Возврат оплаченного платежа переводит его в REFUNDED")
    void refundPayment_CompletedPayment_RefundsPayment() {

        pendingPayment.setStatus(PaymentStatus.COMPLETED);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.refundPayment(paymentId);

        assertEquals(PaymentStatus.REFUNDED, result.getStatus());
    }

    @Test
    @DisplayName("Возврат неоплаченного платежа выбрасывает исключение")
    void refundPayment_PendingPayment_ThrowsException() {

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.refundPayment(paymentId)
        );

        assertTrue(exception.getMessage().contains("оплаченного"));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Повторный возврат платежа выбрасывает исключение")
    void refundPayment_AlreadyRefunded_ThrowsException() {

        pendingPayment.setStatus(PaymentStatus.REFUNDED);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(pendingPayment));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.refundPayment(paymentId)
        );

        verify(paymentRepository, never()).save(any());
    }
}
