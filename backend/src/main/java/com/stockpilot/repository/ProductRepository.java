package com.stockpilot.repository;

import com.stockpilot.entity.Product;
import com.stockpilot.entity.TrackingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    @Query("SELECT DISTINCT p FROM Product p " +
           "LEFT JOIN p.brand b " +
           "LEFT JOIN ProductBarcode pb ON pb.product = p " +
           "WHERE (:q IS NULL OR :q = '' OR " +
           "  LOWER(p.productName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "  LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "  LOWER(COALESCE(p.model, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "  LOWER(COALESCE(pb.barcodeValue, '')) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:brandId IS NULL OR b.id = :brandId) " +
           "AND (:trackingType IS NULL OR p.trackingType = :trackingType) " +
           "AND (:active IS NULL OR p.active = :active)")
    Page<Product> searchProducts(
            @Param("q") String q,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("trackingType") TrackingType trackingType,
            @Param("active") Boolean active,
            Pageable pageable);

    long countByActiveTrue();
}
