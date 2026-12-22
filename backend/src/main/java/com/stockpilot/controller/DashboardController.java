package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.entity.Location;
import com.stockpilot.repository.*;
import com.stockpilot.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final LocationRepository locationRepository;
    private final InventoryRepository inventoryRepository;
    private final PurchaseRepository purchaseRepository;
    private final StockOutRepository stockOutRepository;
    private final StockTransferRepository transferRepository;
    private final StockMovementRepository movementRepository;
    private final InventoryService inventoryService;
    private final PurchaseService purchaseService;
    private final StockOutService stockOutService;
    private final StockTransferService transferService;

    public DashboardController(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository,
            LocationRepository locationRepository,
            InventoryRepository inventoryRepository,
            PurchaseRepository purchaseRepository,
            StockOutRepository stockOutRepository,
            StockTransferRepository transferRepository,
            StockMovementRepository movementRepository,
            InventoryService inventoryService,
            PurchaseService purchaseService,
            StockOutService stockOutService,
            StockTransferService transferService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.locationRepository = locationRepository;
        this.inventoryRepository = inventoryRepository;
        this.purchaseRepository = purchaseRepository;
        this.stockOutRepository = stockOutRepository;
        this.transferRepository = transferRepository;
        this.movementRepository = movementRepository;
        this.inventoryService = inventoryService;
        this.purchaseService = purchaseService;
        this.stockOutService = stockOutService;
        this.transferService = transferService;
    }

    @GetMapping("/summary")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary(@RequestParam(required = false) Long locationId) {
        List<InventoryRowDto> lowStock = inventoryService.getLowStock(locationId);
        List<Location> locations = locationRepository.findAll();

        List<Map<String, Object>> locationSummary = locations.stream().map(loc -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", loc.getId());
            m.put("locationName", loc.getLocationName());
            m.put("locationCode", loc.getLocationCode());
            m.put("locationType", loc.getLocationType().name());
            m.put("totalUnits", inventoryRepository.sumQuantityByLocationId(loc.getId()));
            m.put("active", loc.getActive());
            return m;
        }).toList();

        long totalStock = locationId != null
                ? inventoryRepository.sumQuantityByLocationId(locationId)
                : inventoryRepository.sumTotalQuantity();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalProducts", productRepository.countByActiveTrue());
        data.put("totalStock", totalStock);
        data.put("totalCategories", categoryRepository.count());
        data.put("totalSuppliers", supplierRepository.count());
        data.put("totalLocations", locations.size());
        data.put("lowStockCount", lowStock.size());
        data.put("locationSummary", locationSummary);
        data.put("recentPurchases", purchaseRepository.findTop5ByOrderByCreatedAtDesc().stream().map(purchaseService::toDto).toList());
        data.put("recentStockOuts", stockOutRepository.findTop5ByOrderByCreatedAtDesc().stream().map(stockOutService::toDto).toList());
        data.put("recentTransfers", transferRepository.findTop5ByOrderByCreatedAtDesc().stream().map(transferService::toDto).toList());
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @GetMapping("/low-stock")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> lowStock(@RequestParam(required = false) Long locationId) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getLowStock(locationId)));
    }

    @GetMapping("/recent-movements")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<MovementDto>>> recentMovements() {
        return ResponseEntity.ok(ApiResponse.ok(
                movementRepository.findTop15ByOrderByMovementDateDesc().stream()
                        .map(inventoryService::toMovementDto).toList()));
    }
}
