package com.stockpilot.repository;

import com.stockpilot.entity.StockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
    boolean existsByTransferNumber(String transferNumber);
    List<StockTransfer> findAllByOrderByCreatedAtDesc();
    List<StockTransfer> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT t FROM StockTransfer t WHERE " +
           "(:locationId IS NULL OR t.sourceLocation.id = :locationId OR t.destinationLocation.id = :locationId) AND " +
           "(:from IS NULL OR t.transferDate >= :from) AND " +
           "(:to IS NULL OR t.transferDate <= :to) " +
           "ORDER BY t.transferDate DESC")
    List<StockTransfer> findFiltered(
            @Param("locationId") Long locationId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
