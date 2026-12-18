
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Payment;
import com.milktrack.milktrack.entity.Vendor;

import com.milktrack.milktrack.repository.PaymentRepository;
import com.milktrack.milktrack.repository.MilkCollectionRepository;
import com.milktrack.milktrack.repository.VendorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MilkCollectionRepository collectionRepository;
    private final VendorRepository vendorRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            MilkCollectionRepository collectionRepository,
            VendorRepository vendorRepository) {

        this.paymentRepository = paymentRepository;
        this.collectionRepository = collectionRepository;
        this.vendorRepository = vendorRepository;
    }

    // Get the first day of the selected month
    private LocalDateTime getStartDate(LocalDate date) {

        return date.withDayOfMonth(1).atStartOfDay();
    }

    // Get the first day of the next month
    private LocalDateTime getEndDate(LocalDate date) {

        return date.withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();
    }

    // Calculate vendor's monthly milk earnings
    public BigDecimal getMonthlyEarnings(
            Integer vendorId,
            LocalDate month) {

        return collectionRepository.getMonthlyVendorEarnings(
                vendorId,
                getStartDate(month),
                getEndDate(month)
        );
    }

    // Calculate total payments made to a vendor
    public BigDecimal getMonthlyPaidAmount(
            Integer vendorId,
            LocalDate month) {

        return paymentRepository.getMonthlyPaidAmount(
                vendorId,
                getStartDate(month),
                getEndDate(month)
        );
    }

    // Calculate vendor's pending amount
    public BigDecimal getPendingAmount(
            Integer vendorId,
            LocalDate month) {

        BigDecimal earnings =
                getMonthlyEarnings(vendorId, month);

        BigDecimal paid =
                getMonthlyPaidAmount(vendorId, month);

        return earnings.subtract(paid);
    }

    // Record a partial payment
    @Transactional
    public Payment recordPayment(
            Integer vendorId,
            BigDecimal amount,
            String paymentMode,
            String remarks) {

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Vendor not found."
                        ));

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        LocalDate today = LocalDate.now();

        BigDecimal pending =
                getPendingAmount(vendorId, today);

        if (amount.compareTo(pending) > 0) {

            throw new IllegalArgumentException(
                    "Payment exceeds the pending balance."
            );
        }

        if (paymentMode == null || paymentMode.isBlank()) {

            throw new IllegalArgumentException(
                    "Please select a payment mode."
            );
        }

        Payment payment = new Payment();

        payment.setVendor(vendor);
        payment.setAmount(amount);
        payment.setPaymentMode(paymentMode);
        payment.setRemarks(remarks);

        return paymentRepository.save(payment);
    }

    // Get complete payment history of a vendor
    public List<Payment> getPaymentHistory(Integer vendorId) {

        return paymentRepository
                .findByVendorVendorIdOrderByPaymentDateDesc(
                        vendorId
                );
    }

    // Get payment history for a particular month
    public List<Payment> getMonthlyPaymentHistory(
            Integer vendorId,
            LocalDate month) {

        return paymentRepository
                .findByVendorVendorIdAndPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateDesc(
                        vendorId,
                        getStartDate(month),
                        getEndDate(month)
                );
    }

    // Calculate total pending payments for all vendors
    public BigDecimal getTotalPendingForCurrentMonth() {

        LocalDate currentMonth = LocalDate.now();

        List<Vendor> vendors = vendorRepository.findAll();

        BigDecimal totalPending = BigDecimal.ZERO;

        for (Vendor vendor : vendors) {

            BigDecimal pending = getPendingAmount(
                    vendor.getVendorId(),
                    currentMonth
            );

            totalPending = totalPending.add(pending);
        }

        return totalPending;
    }
}
