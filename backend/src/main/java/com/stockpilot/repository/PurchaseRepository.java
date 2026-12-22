package com.stockpilot.repository;

import com.stockpilot.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    boolean existsByPurchaseNumber(String purchaseNumber);
    List<Purchase> findAllByOrderByCreatedAtDesc();
    List<Purchase> findTop5ByOrderByCreatedAtDesc();
    List<Purchase> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);

    @Query("SELECT p FROM Purchase p WHERE " +
           "(:locationId IS NULL OR p.location.id = :locationId) AND " +
           "(:from IS NULL OR p.purchaseDate >= :from) AND " +
           "(:to IS NULL OR p.purchaseDate <= :to) " +
           "ORDER BY p.purchaseDate DESC")
    List<Purchase> findFiltered(
            @Param("locationId") Long locationId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
