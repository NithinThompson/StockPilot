package com.stockpilot.repository;

import com.stockpilot.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    @Query("SELECT s FROM Supplier s WHERE " +
           "LOWER(s.supplierName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(COALESCE(s.email, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(COALESCE(s.contactNumber, '')) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY s.supplierName ASC")
    List<Supplier> search(@Param("q") String q);
}
