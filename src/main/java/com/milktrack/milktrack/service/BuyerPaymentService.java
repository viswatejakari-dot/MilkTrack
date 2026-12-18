
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Buyer;
import com.milktrack.milktrack.entity.BuyerPayment;

import com.milktrack.milktrack.repository.BuyerRepository;
import com.milktrack.milktrack.repository.BuyerPaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class BuyerPaymentService {

    private final BuyerPaymentRepository paymentRepository;
    private final BuyerRepository buyerRepository;
    private final BuyerSaleService buyerSaleService;

    public BuyerPaymentService(
            BuyerPaymentRepository paymentRepository,
            BuyerRepository buyerRepository,
            BuyerSaleService buyerSaleService) {

        this.paymentRepository = paymentRepository;
        this.buyerRepository = buyerRepository;
        this.buyerSaleService = buyerSaleService;
    }

    // Get monthly bill
    public BigDecimal getMonthlyBill(
            Integer buyerId,
            LocalDate month) {

        return buyerSaleService.getMonthlyBill(buyerId, month);
    }

    // Get monthly milk quantity
    public BigDecimal getMonthlyLitres(
            Integer buyerId,
            LocalDate month) {

        return buyerSaleService.getMonthlyLitres(
                buyerId,
                month.getYear(),
                month.getMonthValue()
        );
    }

    // Get total amount paid for selected billing month
    public BigDecimal getMonthlyPaidAmount(
            Integer buyerId,
            LocalDate month) {

        LocalDate billingMonth = month.withDayOfMonth(1);

        List<BuyerPayment> payments =
                paymentRepository
                        .findByBuyerBuyerIdAndBillingMonthOrderByPaymentDateDesc(
                                buyerId,
                                billingMonth
                        );

        return payments.stream()
                .map(BuyerPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Calculate pending balance
    public BigDecimal getPendingAmount(
            Integer buyerId,
            LocalDate month) {

        BigDecimal bill = getMonthlyBill(buyerId, month);

        BigDecimal paid = getMonthlyPaidAmount(buyerId, month);

        return bill.subtract(paid);
    }

    // Record full or partial payment against selected billing month
    @Transactional
    public BuyerPayment recordPayment(
            Integer buyerId,
            BigDecimal amount,
            String paymentMode,
            String remarks,
            LocalDate month) {

        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer not found.")
                );

        if (month == null) {
            throw new IllegalArgumentException(
                    "Please select a billing month."
            );
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (paymentMode == null || paymentMode.isBlank()) {

            throw new IllegalArgumentException(
                    "Please select a payment mode."
            );
        }

        BigDecimal pending = getPendingAmount(buyerId, month);

        if (pending.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "There is no pending balance for this month."
            );
        }

        if (amount.compareTo(pending) > 0) {
            throw new IllegalArgumentException(
                    "Payment exceeds the pending balance."
            );
        }

        BuyerPayment payment = new BuyerPayment();

        payment.setBuyer(buyer);
        payment.setAmount(amount);
        payment.setBillingMonth(month.withDayOfMonth(1));
        payment.setPaymentMode(paymentMode);
        payment.setRemarks(remarks);

        return paymentRepository.save(payment);
    }

    // Get complete payment history
    public List<BuyerPayment> getPaymentHistory(Integer buyerId) {

        return paymentRepository
                .findByBuyerBuyerIdOrderByPaymentDateDesc(buyerId);
    }

    // Get payment history for selected billing month
    public List<BuyerPayment> getMonthlyPaymentHistory(
            Integer buyerId,
            LocalDate month) {

        return paymentRepository
                .findByBuyerBuyerIdAndBillingMonthOrderByPaymentDateDesc(
                        buyerId,
                        month.withDayOfMonth(1)
                );
    }
}
