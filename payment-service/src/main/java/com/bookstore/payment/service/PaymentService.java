package com.bookstore.payment.service;

import com.bookstore.payment.entity.Payment;
import com.bookstore.payment.entity.PaymentStatus;
import com.bookstore.payment.repository.PaymentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Создание платёжной операции
    @Transactional
    public Payment createPayment(UUID orderId, BigDecimal amount) {

        Payment payment = new Payment(orderId, amount);

        return paymentRepository.save(payment);
    }

    // Обработка платежа (имитация платёжного провайдера)
    @Transactional
    public Payment processPayment(UUID paymentId, boolean simulateFailure) {

        Payment payment = getPayment(paymentId);

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Платёж уже обработан: " + paymentId
            );
        }

        if (simulateFailure) {
            payment.setStatus(PaymentStatus.FAILED);

            // Событие PaymentFailed
            log.info("PaymentFailed: payment {} for order {} failed",
                    payment.getId(), payment.getOrderId());
        } else {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setTransactionId(
                    "txn-" + UUID.randomUUID()
            );

            // Событие PaymentCompleted
            log.info("PaymentCompleted: payment {} for order {} completed",
                    payment.getId(), payment.getOrderId());
        }

        return paymentRepository.save(payment);
    }

    // Получение статуса платежа
    @Transactional(readOnly = true)
    public Payment getPayment(UUID paymentId) {

        return paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Платёж не найден: " + paymentId
                        )
                );
    }

    // Возврат платежа
    @Transactional
    public Payment refundPayment(UUID paymentId) {

        Payment payment = getPayment(paymentId);

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Возврат возможен только для оплаченного платежа"
            );
        }

        payment.setStatus(PaymentStatus.REFUNDED);

        return paymentRepository.save(payment);
    }
}
