package com.stockpilot.repository;

import com.stockpilot.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    boolean existsByBrandNameIgnoreCase(String brandName);
    boolean existsByBrandNameIgnoreCaseAndIdNot(String brandName, Long id);
    List<Brand> findByActiveTrueOrderByBrandNameAsc();
}
