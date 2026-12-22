package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.service.StockAdjustmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/adjustments")
public class StockAdjustmentController {

    private final StockAdjustmentService adjustmentService;

    public StockAdjustmentController(StockAdjustmentService adjustmentService) {
        this.adjustmentService = adjustmentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AdjustmentDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(adjustmentService.list()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdjustmentDto>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(adjustmentService.get(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdjustmentDto>> create(@Valid @RequestBody CreateAdjustmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Stock adjustment recorded successfully", adjustmentService.create(request)));
    }
}
