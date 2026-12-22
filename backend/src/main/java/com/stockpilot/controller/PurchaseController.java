package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PurchaseDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(purchaseService.list()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseDto>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(purchaseService.get(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseDto>> create(@Valid @RequestBody CreatePurchaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Purchase created successfully", purchaseService.create(request)));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<PurchaseDto>> confirm(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPurchaseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Purchase confirmed and stock updated", purchaseService.confirm(id, request)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<PurchaseDto>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Purchase cancelled", purchaseService.cancel(id)));
    }
}
