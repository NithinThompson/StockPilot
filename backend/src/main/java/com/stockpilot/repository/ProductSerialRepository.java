package com.stockpilot.repository;

import com.stockpilot.entity.ProductSerial;
import com.stockpilot.entity.SerialStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductSerialRepository extends JpaRepository<ProductSerial, Long> {
    boolean existsBySerialNumberIgnoreCase(String serialNumber);
    Optional<ProductSerial> findBySerialNumberIgnoreCase(String serialNumber);
    List<ProductSerial> findByProductIdAndLocationIdAndStatus(Long productId, Long locationId, SerialStatus status);
    List<ProductSerial> findByProductIdOrderByCreatedAtDesc(Long productId);
    List<ProductSerial> findByLocationIdAndStatus(Long locationId, SerialStatus status);
    long countByProductIdAndLocationIdAndStatus(Long productId, Long locationId, SerialStatus status);
}
