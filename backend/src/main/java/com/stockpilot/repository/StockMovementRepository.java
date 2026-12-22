package com.stockpilot.repository;

import com.stockpilot.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findTop15ByOrderByMovementDateDesc();

    @Query("SELECT m FROM StockMovement m " +
           "WHERE (:productId IS NULL OR m.product.id = :productId) " +
           "AND (:locationId IS NULL OR m.sourceLocation.id = :locationId OR m.destinationLocation.id = :locationId) " +
           "ORDER BY m.movementDate DESC, m.id DESC")
    Page<StockMovement> findMovements(
            @Param("productId") Long productId,
            @Param("locationId") Long locationId,
            Pageable pageable);

    List<StockMovement> findBySerialIdOrderByMovementDateDesc(Long serialId);
}
