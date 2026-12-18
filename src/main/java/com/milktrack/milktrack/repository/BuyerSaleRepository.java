
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.BuyerSale;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BuyerSaleRepository extends JpaRepository<BuyerSale, Long> {

    List<BuyerSale> findByBuyerBuyerIdOrderBySaleDateDesc(
            Integer buyerId
    );

    List<BuyerSale> findByBuyerBuyerIdAndSaleDateGreaterThanEqualAndSaleDateLessThan(
            Integer buyerId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<BuyerSale> findBySaleDate(LocalDate saleDate);

    // Get all buyer sales, newest first
    List<BuyerSale> findAllByOrderBySaleDateDesc();
}
