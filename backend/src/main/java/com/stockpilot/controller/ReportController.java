package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.repository.*;
import com.stockpilot.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
@Transactional(readOnly = true)
public class ReportController {

    private final InventoryService inventoryService;
    private final PurchaseRepository purchaseRepository;
    private final StockOutRepository stockOutRepository;
    private final StockTransferRepository transferRepository;
    private final StockAdjustmentRepository adjustmentRepository;
    private final PurchaseService purchaseService;
    private final StockOutService stockOutService;
    private final StockTransferService transferService;
    private final StockAdjustmentService adjustmentService;

    public ReportController(
            InventoryService inventoryService,
            PurchaseRepository purchaseRepository,
            StockOutRepository stockOutRepository,
            StockTransferRepository transferRepository,
            StockAdjustmentRepository adjustmentRepository,
            PurchaseService purchaseService,
            StockOutService stockOutService,
            StockTransferService transferService,
            StockAdjustmentService adjustmentService) {
        this.inventoryService = inventoryService;
        this.purchaseRepository = purchaseRepository;
        this.stockOutRepository = stockOutRepository;
        this.transferRepository = transferRepository;
        this.adjustmentRepository = adjustmentRepository;
        this.purchaseService = purchaseService;
        this.stockOutService = stockOutService;
        this.transferService = transferService;
        this.adjustmentService = adjustmentService;
    }

    @GetMapping("/overall-stock")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> overallStock(
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.listInventory(null, categoryId, null)));
    }

    @GetMapping("/location-stock")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> locationStock(
            @RequestParam(required = false) Long locationId) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.listInventory(locationId, null, null)));
    }

    @GetMapping("/product-stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> productStock() {
        List<InventoryRowDto> rows = inventoryService.listInventory(null, null, null);
        Map<Long, List<InventoryRowDto>> byProduct = rows.stream()
                .collect(Collectors.groupingBy(InventoryRowDto::productId, LinkedHashMap::new, Collectors.toList()));
        List<Map<String, Object>> result = byProduct.values().stream().map(list -> {
            InventoryRowDto first = list.get(0);
            int total = list.stream().mapToInt(InventoryRowDto::quantity).sum();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productId", first.productId());
            m.put("productName", first.productName());
            m.put("sku", first.sku());
            m.put("categoryName", first.categoryName());
            m.put("trackingType", first.trackingType());
            m.put("minimumStockLevel", first.minimumStockLevel());
            m.put("totalStock", total);
            m.put("lowStock", total <= first.minimumStockLevel());
            return m;
        }).toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/category-stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> categoryStock() {
        List<InventoryRowDto> rows = inventoryService.listInventory(null, null, null);
        Map<String, List<InventoryRowDto>> byCat = rows.stream()
                .collect(Collectors.groupingBy(InventoryRowDto::categoryName, TreeMap::new, Collectors.toList()));
        List<Map<String, Object>> result = byCat.entrySet().stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("categoryName", e.getKey());
            m.put("skuCount", e.getValue().stream().map(InventoryRowDto::productId).distinct().count());
            m.put("totalUnits", e.getValue().stream().mapToInt(InventoryRowDto::quantity).sum());
            m.put("lowStockEntries", e.getValue().stream().filter(InventoryRowDto::lowStock).count());
            return m;
        }).toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/purchases")
    public ResponseEntity<ApiResponse<List<PurchaseDto>>> purchases(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDt = to != null ? to.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                purchaseRepository.findFiltered(locationId, fromDt, toDt).stream().map(purchaseService::toDto).toList()));
    }

    @GetMapping("/stock-outs")
    public ResponseEntity<ApiResponse<List<StockOutDto>>> stockOuts(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDt = to != null ? to.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                stockOutRepository.findFiltered(locationId, fromDt, toDt).stream().map(stockOutService::toDto).toList()));
    }

    @GetMapping("/transfers")
    public ResponseEntity<ApiResponse<List<TransferDto>>> transfers(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDt = to != null ? to.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                transferRepository.findFiltered(locationId, fromDt, toDt).stream().map(transferService::toDto).toList()));
    }

    @GetMapping("/adjustments")
    public ResponseEntity<ApiResponse<List<AdjustmentDto>>> adjustments(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDt = to != null ? to.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                adjustmentRepository.findFiltered(locationId, fromDt, toDt).stream().map(adjustmentService::toDto).toList()));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryRowDto>>> lowStock(
            @RequestParam(required = false) Long locationId) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getLowStock(locationId)));
    }
}
