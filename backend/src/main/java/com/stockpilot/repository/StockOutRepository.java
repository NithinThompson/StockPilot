package com.stockpilot.repository;

import com.stockpilot.entity.StockOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StockOutRepository extends JpaRepository<StockOut, Long> {
    boolean existsByStockOutNumber(String stockOutNumber);
    List<StockOut> findAllByOrderByCreatedAtDesc();
    List<StockOut> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT s FROM StockOut s WHERE " +
           "(:locationId IS NULL OR s.location.id = :locationId) AND " +
           "(:from IS NULL OR s.stockOutDate >= :from) AND " +
           "(:to IS NULL OR s.stockOutDate <= :to) " +
           "ORDER BY s.stockOutDate DESC")
    List<StockOut> findFiltered(
            @Param("locationId") Long locationId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
