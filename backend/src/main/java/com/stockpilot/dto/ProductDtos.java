package com.stockpilot.dto;

import com.stockpilot.entity.MovementType;
import com.stockpilot.entity.SerialStatus;
import com.stockpilot.entity.TrackingType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDtos {

    public record ProductRequest(
            @NotBlank(message = "Product name is required") String productName,
            @NotBlank(message = "SKU is required") String sku,
            @NotNull(message = "Category is required") Long categoryId,
            Long brandId,
            String model,
            String description,
            @NotNull @DecimalMin(value = "0.00") BigDecimal purchasePrice,
            @NotNull @DecimalMin(value = "0.00") BigDecimal sellingPrice,
            @NotNull @Min(0) Integer minimumStockLevel,
            @NotNull TrackingType trackingType,
            Boolean active
    ) {}

    public record StatusRequest(@NotNull Boolean active) {}

    public record BarcodeRequest(
            @NotNull Long productId,
            @NotBlank String barcodeValue,
            @NotBlank String barcodeType
    ) {}

    public record BarcodeDto(
            Long id,
            Long productId,
            String barcodeValue,
            String barcodeType,
            LocalDateTime createdAt
    ) {}

    public record SerialDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            String serialNumber,
            Long locationId,
            String locationName,
            SerialStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record LocationStockDto(
            Long locationId,
            String locationName,
            String locationCode,
            String locationType,
            int quantity
    ) {}

    public record ProductDto(
            Long id,
            String productName,
            String sku,
            Long categoryId,
            String categoryName,
            Long brandId,
            String brandName,
            String model,
            String description,
            BigDecimal purchasePrice,
            BigDecimal sellingPrice,
            Integer minimumStockLevel,
            TrackingType trackingType,
            Boolean active,
            long totalStock,
            List<BarcodeDto> barcodes,
            List<LocationStockDto> locationStocks,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record BarcodeLookupDto(
            BarcodeDto barcode,
            ProductDto product,
            List<SerialDto> availableSerials
    ) {}

    public record OpeningStockRequest(
            @NotNull Long productId,
            @NotNull Long locationId,
            @NotNull @Min(1) Integer quantity,
            List<String> serialNumbers,
            String notes
    ) {}

    public record InventoryRowDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            Long categoryId,
            String categoryName,
            String brandName,
            TrackingType trackingType,
            Integer minimumStockLevel,
            Long locationId,
            String locationName,
            String locationCode,
            String locationType,
            int quantity,
            boolean lowStock,
            LocalDateTime updatedAt
    ) {}

    public record MovementDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            Long serialId,
            String serialNumber,
            Long sourceLocationId,
            String sourceLocationName,
            Long destinationLocationId,
            String destinationLocationName,
            MovementType movementType,
            String referenceType,
            Long referenceId,
            Integer quantityChange,
            String createdByName,
            LocalDateTime movementDate,
            String notes
    ) {}

    public record PageDto<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}
}
