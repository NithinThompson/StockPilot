package com.stockpilot.repository;

import com.stockpilot.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndLocationId(Long productId, Long locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId AND i.location.id = :locationId")
    Optional<Inventory> findByProductIdAndLocationIdForUpdate(
            @Param("productId") Long productId,
            @Param("locationId") Long locationId);

    List<Inventory> findByLocationId(Long locationId);

    List<Inventory> findByProductId(Long productId);

    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i")
    long sumTotalQuantity();

    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i WHERE i.location.id = :locationId")
    long sumQuantityByLocationId(@Param("locationId") Long locationId);

    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i WHERE i.product.id = :productId")
    long sumQuantityByProductId(@Param("productId") Long productId);

    @Query("SELECT i FROM Inventory i JOIN FETCH i.product p JOIN FETCH p.category LEFT JOIN FETCH p.brand JOIN FETCH i.location l " +
           "WHERE (:locationId IS NULL OR l.id = :locationId) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:q IS NULL OR :q = '' OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Inventory> findDetailed(
            @Param("locationId") Long locationId,
            @Param("categoryId") Long categoryId,
            @Param("q") String q);
}
