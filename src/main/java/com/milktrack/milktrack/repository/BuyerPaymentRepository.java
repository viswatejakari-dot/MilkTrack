
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.BuyerPayment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BuyerPaymentRepository extends JpaRepository<BuyerPayment, Long> {

    List<BuyerPayment> findByBuyerBuyerIdAndBillingMonthOrderByPaymentDateDesc(
            Integer buyerId,
            LocalDate billingMonth
    );

    List<BuyerPayment> findByBuyerBuyerIdOrderByPaymentDateDesc(
            Integer buyerId
    );
}
