
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.DailyBuyerPayment;
import com.milktrack.milktrack.repository.DailyBuyerPaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DailyBuyerPaymentService {

    private final DailyBuyerPaymentRepository paymentRepository;

    public DailyBuyerPaymentService(
            DailyBuyerPaymentRepository paymentRepository) {

        this.paymentRepository = paymentRepository;
    }

    // Record daily buyer payment
    @Transactional
    public DailyBuyerPayment recordPayment(
            BigDecimal amount,
            String paymentMode,
            String remarks) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        DailyBuyerPayment payment = new DailyBuyerPayment();

        payment.setAmount(amount);
        payment.setPaymentMode(paymentMode);
        payment.setRemarks(remarks);

        return paymentRepository.save(payment);
    }

    // Get complete payment history
    public List<DailyBuyerPayment> getAllPayments() {

        return paymentRepository
                .findAllByOrderByPaymentDateDesc();
    }

    // Get payments for a selected date
    public List<DailyBuyerPayment> getPaymentsByDate(
            LocalDate date) {

        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();

        return paymentRepository
                .findByPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateDesc(
                        startDate,
                        endDate
                );
    }

    // Calculate total amount received today
    public BigDecimal getTodayTotal() {

        return getPaymentsByDate(LocalDate.now())
                .stream()
                .map(DailyBuyerPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
