
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Buyer;
import com.milktrack.milktrack.entity.BuyerSale;

import com.milktrack.milktrack.repository.BuyerRepository;
import com.milktrack.milktrack.repository.BuyerSaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class BuyerSaleService {

    private static final BigDecimal FIXED_RATE =
            new BigDecimal("90.00");

    private final BuyerSaleRepository buyerSaleRepository;
    private final BuyerRepository buyerRepository;

    public BuyerSaleService(
            BuyerSaleRepository buyerSaleRepository,
            BuyerRepository buyerRepository) {

        this.buyerSaleRepository = buyerSaleRepository;
        this.buyerRepository = buyerRepository;
    }

    @Transactional
    public BuyerSale recordSale(
            Integer buyerId,
            BigDecimal litres,
            LocalDate saleDate,
            BigDecimal adjustedAmount) {

        Buyer buyer = buyerRepository.findById(buyerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer not found."));

        if (!buyer.isActive()) {
            throw new IllegalArgumentException(
                    "This buyer is inactive and cannot receive new milk sales."
            );
        }

        if (litres == null || litres.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Milk quantity must be greater than zero."
            );
        }

        if (saleDate == null) {
            throw new IllegalArgumentException(
                    "Please select a delivery date."
            );
        }

        BigDecimal calculatedAmount = litres
                .multiply(FIXED_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalAmount = adjustedAmount == null
                ? calculatedAmount
                : adjustedAmount.setScale(2, RoundingMode.HALF_UP);

        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Final amount cannot be negative."
            );
        }

        BuyerSale sale = new BuyerSale();

        sale.setBuyer(buyer);
        sale.setSaleDate(saleDate);
        sale.setLitres(litres);
        sale.setRate(FIXED_RATE);
        sale.setCalculatedAmount(calculatedAmount);
        sale.setFinalAmount(finalAmount);

        return buyerSaleRepository.save(sale);
    }

    public List<BuyerSale> getAllSales() {
        return buyerSaleRepository.findAllByOrderBySaleDateDesc();
    }

    public List<BuyerSale> getBuyerSales(Integer buyerId) {
        return buyerSaleRepository
                .findByBuyerBuyerIdOrderBySaleDateDesc(buyerId);
    }

    public List<BuyerSale> getMonthlySales(
            Integer buyerId,
            int year,
            int month) {

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1);

        return buyerSaleRepository
                .findByBuyerBuyerIdAndSaleDateGreaterThanEqualAndSaleDateLessThan(
                        buyerId,
                        startDate,
                        endDate
                );
    }

    public BigDecimal getMonthlyLitres(
            Integer buyerId,
            int year,
            int month) {

        return getMonthlySales(buyerId, year, month)
                .stream()
                .map(BuyerSale::getLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getMonthlyBill(
            Integer buyerId,
            int year,
            int month) {

        return getMonthlySales(buyerId, year, month)
                .stream()
                .map(BuyerSale::getFinalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Compatibility method for BuyerPaymentService
    public BigDecimal getMonthlyBill(
            Integer buyerId,
            LocalDate month) {

        return getMonthlyBill(
                buyerId,
                month.getYear(),
                month.getMonthValue()
        );
    }
}
