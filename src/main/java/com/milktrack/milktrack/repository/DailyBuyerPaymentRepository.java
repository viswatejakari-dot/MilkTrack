
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.DailyBuyerPayment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DailyBuyerPaymentRepository
        extends JpaRepository<DailyBuyerPayment, Long> {

    // Get all daily buyer payments
    List<DailyBuyerPayment> findAllByOrderByPaymentDateDesc();

    // Get payments received during a selected day
    List<DailyBuyerPayment> findByPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateDesc(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

}
