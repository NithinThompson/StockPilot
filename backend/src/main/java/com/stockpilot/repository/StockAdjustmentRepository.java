package com.stockpilot.repository;

import com.stockpilot.entity.StockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, Long> {
    boolean existsByAdjustmentNumber(String adjustmentNumber);
    List<StockAdjustment> findAllByOrderByCreatedAtDesc();

    @Query("SELECT a FROM StockAdjustment a WHERE " +
           "(:locationId IS NULL OR a.location.id = :locationId) AND " +
           "(:from IS NULL OR a.adjustmentDate >= :from) AND " +
           "(:to IS NULL OR a.adjustmentDate <= :to) " +
           "ORDER BY a.adjustmentDate DESC")
    List<StockAdjustment> findFiltered(
            @Param("locationId") Long locationId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
