
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.MilkCollection;
import com.milktrack.milktrack.entity.Vendor;

import com.milktrack.milktrack.repository.MilkCollectionRepository;
import com.milktrack.milktrack.repository.VendorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MilkCollectionService {

    private final MilkCollectionRepository collectionRepository;
    private final VendorRepository vendorRepository;

    private static final BigDecimal BASE_FAT =
            new BigDecimal("10.0");

    private static final BigDecimal BASE_RATE =
            new BigDecimal("87.00");

    public MilkCollectionService(
            MilkCollectionRepository collectionRepository,
            VendorRepository vendorRepository) {

        this.collectionRepository = collectionRepository;
        this.vendorRepository = vendorRepository;
    }

    // Validate collection details
    private void validateCollection(
            String session,
            BigDecimal litres,
            BigDecimal fat,
            LocalDateTime collectionDate) {

        if (session == null ||
                !(session.equals("Morning") || session.equals("Evening"))) {

            throw new IllegalArgumentException(
                    "Please select a valid collection session."
            );
        }

        if (litres == null ||
                litres.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Milk quantity must be greater than zero."
            );
        }

        if (fat == null ||
                fat.compareTo(BigDecimal.ZERO) <= 0 ||
                fat.compareTo(new BigDecimal("15")) > 0) {

            throw new IllegalArgumentException(
                    "Fat percentage must be greater than 0 and at most 15."
            );
        }

        if (collectionDate == null) {

            throw new IllegalArgumentException(
                    "Collection date is required."
            );
        }

        // Prevent future collection dates
        if (collectionDate.toLocalDate().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Future collection dates are not allowed."
            );
        }
    }

    // Calculate rate
    private BigDecimal calculateRate(BigDecimal fat) {

        return fat.multiply(BASE_RATE)
                .divide(BASE_FAT, 2, RoundingMode.HALF_UP);
    }

    // Calculate total amount
    private BigDecimal calculateAmount(
            BigDecimal litres,
            BigDecimal rate) {

        return litres.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Save today's milk collection
    @Transactional
    public MilkCollection saveCollection(
            Integer vendorId,
            String session,
            BigDecimal litres,
            BigDecimal fat) {

        return saveCollection(
                vendorId,
                session,
                litres,
                fat,
                LocalDateTime.now()
        );
    }

    // Save milk collection with selected date
    @Transactional
    public MilkCollection saveCollection(
            Integer vendorId,
            String session,
            BigDecimal litres,
            BigDecimal fat,
            LocalDateTime collectionDate) {

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vendor not found. Please select a registered vendor."
                ));

        if (!vendor.isActive()) {

            throw new IllegalArgumentException(
                    "This vendor is inactive and cannot submit new milk collections."
            );
        }

        validateCollection(
                session,
                litres,
                fat,
                collectionDate
        );

        BigDecimal rate = calculateRate(fat);

        BigDecimal totalAmount = calculateAmount(litres, rate);

        MilkCollection collection = new MilkCollection();

        collection.setVendor(vendor);
        collection.setSession(session);
        collection.setLitres(litres);
        collection.setFat(fat);
        collection.setRate(rate);
        collection.setTotalAmount(totalAmount);
        collection.setCollectionDate(collectionDate);

        return collectionRepository.save(collection);
    }

    // Find collection using Collection ID
    public MilkCollection getCollectionById(Long collectionId) {

        return collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Milk collection record not found."
                ));
    }

    // Update existing milk collection
    @Transactional
    public MilkCollection updateCollection(
            Long collectionId,
            String session,
            BigDecimal litres,
            BigDecimal fat,
            LocalDateTime collectionDate) {

        MilkCollection existingCollection =
                getCollectionById(collectionId);

        validateCollection(
                session,
                litres,
                fat,
                collectionDate
        );

        BigDecimal rate = calculateRate(fat);

        BigDecimal totalAmount =
                calculateAmount(litres, rate);

        existingCollection.setSession(session);
        existingCollection.setLitres(litres);
        existingCollection.setFat(fat);
        existingCollection.setRate(rate);
        existingCollection.setTotalAmount(totalAmount);
        existingCollection.setCollectionDate(collectionDate);

        return collectionRepository.save(existingCollection);
    }

    // Delete existing milk collection
    @Transactional
    public void deleteCollection(Long collectionId) {

        MilkCollection collection =
                getCollectionById(collectionId);

        collectionRepository.delete(collection);
    }

    // Get all collections: latest entered first
    public List<MilkCollection> getAllCollections() {

        return collectionRepository
                .findAllByOrderByCollectionIdDesc();
    }

    // Get today's milk collections: latest entered first
    public List<MilkCollection> getTodayCollections() {

        LocalDate today = LocalDate.now();

        LocalDateTime startDate = today.atStartOfDay();
        LocalDateTime endDate = today.plusDays(1).atStartOfDay();

        return collectionRepository
                .findByCollectionDateGreaterThanEqualAndCollectionDateLessThanOrderByCollectionIdDesc(
                        startDate,
                        endDate
                );
    }

    // Get collections by vendor
    public List<MilkCollection> getCollectionsByVendor(
            Integer vendorId) {

        return collectionRepository
                .findByVendorVendorId(vendorId);
    }

    // Get today's total litres
    public BigDecimal getTodayTotalLitres() {

        return collectionRepository.getTodayTotalLitres();
    }

    // Get today's total amount
    public BigDecimal getTodayTotalAmount() {

        return collectionRepository.getTodayTotalAmount();
    }

    // Get total milk litres for a selected date and session
    public BigDecimal getDailySessionLitres(
            LocalDate date,
            String session) {

        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();

        return collectionRepository.getDailySessionLitres(
                session,
                startDate,
                endDate
        );
    }

    // Get total amount for a selected date and session
    public BigDecimal getDailySessionAmount(
            LocalDate date,
            String session) {

        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();

        return collectionRepository.getDailySessionAmount(
                session,
                startDate,
                endDate
        );
    }

    // Get vendor collections for a selected month
    public List<MilkCollection> getMonthlyVendorCollections(
            Integer vendorId,
            LocalDate month) {

        LocalDateTime startDate = month
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime endDate = month
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        return collectionRepository
                .findByVendorVendorIdAndCollectionDateGreaterThanEqualAndCollectionDateLessThanOrderByCollectionDateDesc(
                        vendorId,
                        startDate,
                        endDate
                );
    }

    // Get vendor's total monthly milk quantity
    public BigDecimal getMonthlyVendorLitres(
            Integer vendorId,
            LocalDate month) {

        LocalDateTime startDate = month
                .withDayOfMonth(1)
                .atStartOfDay();

        LocalDateTime endDate = month
                .withDayOfMonth(1)
                .plusMonths(1)
                .atStartOfDay();

        return collectionRepository.getMonthlyVendorLitres(
                vendorId,
                startDate,
                endDate
        );
    }
}
