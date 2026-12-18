
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.MilkCollection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MilkCollectionRepository
        extends JpaRepository<MilkCollection, Long> {

    // Get all collections of a particular vendor
    List<MilkCollection> findByVendorVendorId(Integer vendorId);

    // Get all collections ordered by latest entered ID
    List<MilkCollection> findAllByOrderByCollectionIdDesc();

    // Get today's collections ordered by latest entered ID
    List<MilkCollection>
    findByCollectionDateGreaterThanEqualAndCollectionDateLessThanOrderByCollectionIdDesc(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // Today's total milk collection
    @Query(value = """
        SELECT COALESCE(SUM(litres), 0)
        FROM milk_collections
        WHERE DATE(collection_date) = CURRENT_DATE
        """, nativeQuery = true)
    BigDecimal getTodayTotalLitres();

    // Today's total collection amount
    @Query(value = """
        SELECT COALESCE(SUM(total_amount), 0)
        FROM milk_collections
        WHERE DATE(collection_date) = CURRENT_DATE
        """, nativeQuery = true)
    BigDecimal getTodayTotalAmount();

    // Get total litres for a particular date and session
    @Query("""
        SELECT COALESCE(SUM(m.litres), 0)
        FROM MilkCollection m
        WHERE m.session = :session
        AND m.collectionDate >= :startDate
        AND m.collectionDate < :endDate
    """)
    BigDecimal getDailySessionLitres(
            @Param("session") String session,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Get total amount for a particular date and session
    @Query("""
        SELECT COALESCE(SUM(m.totalAmount), 0)
        FROM MilkCollection m
        WHERE m.session = :session
        AND m.collectionDate >= :startDate
        AND m.collectionDate < :endDate
    """)
    BigDecimal getDailySessionAmount(
            @Param("session") String session,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Monthly earnings of a particular vendor
    @Query("""
        SELECT COALESCE(SUM(m.totalAmount), 0)
        FROM MilkCollection m
        WHERE m.vendor.vendorId = :vendorId
        AND m.collectionDate >= :startDate
        AND m.collectionDate < :endDate
    """)
    BigDecimal getMonthlyVendorEarnings(
            @Param("vendorId") Integer vendorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Get vendor collections for a selected month
    List<MilkCollection>
    findByVendorVendorIdAndCollectionDateGreaterThanEqualAndCollectionDateLessThanOrderByCollectionDateDesc(
            Integer vendorId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // Calculate vendor's total monthly milk quantity
    @Query("""
        SELECT COALESCE(SUM(m.litres), 0)
        FROM MilkCollection m
        WHERE m.vendor.vendorId = :vendorId
        AND m.collectionDate >= :startDate
        AND m.collectionDate < :endDate
    """)
    BigDecimal getMonthlyVendorLitres(
            @Param("vendorId") Integer vendorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
