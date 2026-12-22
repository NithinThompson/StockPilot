package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> list(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.listInventory(locationId, categoryId, q)));
    }

    @GetMapping("/location/{id}")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> byLocation(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getByLocation(id)));
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> byProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getByProduct(id)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> lowStock(@RequestParam(required = false) Long locationId) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getLowStock(locationId)));
    }

    @GetMapping("/movements")
    public ResponseEntity<ApiResponse<PageDto<MovementDto>>> movements(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long locationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getMovements(productId, locationId, page, size)));
    }

    @GetMapping("/serials/lookup/{serialNumber}")
    public ResponseEntity<ApiResponse<SerialDto>> lookupSerial(@PathVariable String serialNumber) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.lookupSerial(serialNumber)));
    }

    @PostMapping("/opening-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<InventoryRowDto>> openingStock(@Valid @RequestBody OpeningStockRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Opening stock recorded successfully", inventoryService.recordOpeningStock(request)));
    }
}
