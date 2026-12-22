package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.service.StockTransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transfers")
public class StockTransferController {

    private final StockTransferService transferService;

    public StockTransferController(StockTransferService transferService) {
        this.transferService = transferService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransferDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(transferService.list()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransferDto>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(transferService.get(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransferDto>> create(@Valid @RequestBody CreateTransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Transfer created successfully", transferService.create(request)));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<TransferDto>> confirm(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPurchaseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Transfer confirmed and locations updated", transferService.confirm(id, request)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<TransferDto>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Transfer cancelled", transferService.cancel(id)));
    }
}
