
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    // Get all payments made to a particular vendor
    List<Payment> findByVendorVendorIdOrderByPaymentDateDesc(
            Integer vendorId
    );

    // Get payments made to a vendor during a selected month
    List<Payment> findByVendorVendorIdAndPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateDesc(
            Integer vendorId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // Calculate total payments made to a vendor during a month
    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.vendor.vendorId = :vendorId
        AND p.paymentDate >= :startDate
        AND p.paymentDate < :endDate
    """)
    BigDecimal getMonthlyPaidAmount(
            @Param("vendorId") Integer vendorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
