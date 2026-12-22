package com.stockpilot.controller;

import com.stockpilot.dto.ApiResponse;
import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.entity.SerialStatus;
import com.stockpilot.entity.TrackingType;
import com.stockpilot.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageDto<ProductDto>>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) TrackingType trackingType,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                productService.searchProducts(q, categoryId, brandId, trackingType, active, page, size)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageDto<ProductDto>>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) TrackingType trackingType,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                productService.searchProducts(q, categoryId, brandId, trackingType, active, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProduct(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto>> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", productService.createProduct(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto>> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product updated successfully", productService.updateProduct(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto>> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product status updated", productService.updateStatus(id, request.active())));
    }

    @GetMapping("/{id}/barcodes")
    public ResponseEntity<ApiResponse<List<BarcodeDto>>> barcodes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductBarcodes(id)));
    }

    @GetMapping("/{id}/serials")
    public ResponseEntity<ApiResponse<List<SerialDto>>> serials(
            @PathVariable Long id,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) SerialStatus status) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductSerials(id, locationId, status)));
    }
}
