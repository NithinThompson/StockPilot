package com.stockpilot.repository;

import com.stockpilot.entity.ProductBarcode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductBarcodeRepository extends JpaRepository<ProductBarcode, Long> {
    boolean existsByBarcodeValueIgnoreCase(String barcodeValue);
    Optional<ProductBarcode> findByBarcodeValueIgnoreCase(String barcodeValue);
    List<ProductBarcode> findByProductId(Long productId);
}
