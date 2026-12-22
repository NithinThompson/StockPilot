package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.service.StockOutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stock-outs")
public class StockOutController {

    private final StockOutService stockOutService;

    public StockOutController(StockOutService stockOutService) {
        this.stockOutService = stockOutService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StockOutDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(stockOutService.list()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StockOutDto>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(stockOutService.get(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StockOutDto>> create(@Valid @RequestBody CreateStockOutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Stock-out recorded successfully", stockOutService.create(request)));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<StockOutDto>> confirm(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPurchaseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Stock-out confirmed and inventory updated", stockOutService.confirm(id, request)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<StockOutDto>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Stock-out cancelled", stockOutService.cancel(id)));
    }
}
