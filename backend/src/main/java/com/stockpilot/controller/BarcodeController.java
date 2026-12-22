package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/barcodes")
public class BarcodeController {

    private final ProductService productService;

    public BarcodeController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BarcodeDto>> register(@Valid @RequestBody BarcodeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Barcode registered successfully", productService.registerBarcode(request)));
    }

    @GetMapping("/lookup/{value}")
    public ResponseEntity<ApiResponse<BarcodeLookupDto>> lookup(
            @PathVariable String value,
            @RequestParam(required = false) Long locationId) {
        return ResponseEntity.ok(ApiResponse.ok(productService.lookupBarcode(value, locationId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.deleteBarcode(id);
        return ResponseEntity.ok(ApiResponse.ok("Barcode mapping removed", null));
    }
}
