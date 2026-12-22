package com.stockpilot.repository;

import com.stockpilot.entity.Location;
import com.stockpilot.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {
    boolean existsByLocationCodeIgnoreCase(String locationCode);
    boolean existsByLocationCodeIgnoreCaseAndIdNot(String locationCode, Long id);
    List<Location> findByLocationTypeAndActiveTrue(LocationType locationType);
    List<Location> findByActiveTrueOrderByLocationNameAsc();
}
