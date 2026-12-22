package com.stockpilot.dto;

import com.stockpilot.entity.TransactionStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionDtos {

    // Purchases
    public record PurchaseItemRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
            List<String> serialNumbers
    ) {}

    public record CreatePurchaseRequest(
            @NotNull Long supplierId,
            @NotNull Long locationId,
            boolean confirmImmediately,
            @NotEmpty @Valid List<PurchaseItemRequest> items
    ) {}

    public record ConfirmPurchaseRequest(
            List<ItemSerials> itemSerials
    ) {}

    public record ItemSerials(
            @NotNull Long productId,
            List<String> serialNumbers
    ) {}

    public record PurchaseItemDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            String trackingType,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}

    public record PurchaseDto(
            Long id,
            String purchaseNumber,
            Long supplierId,
            String supplierName,
            Long locationId,
            String locationName,
            LocalDateTime purchaseDate,
            TransactionStatus status,
            BigDecimal totalAmount,
            String createdByName,
            LocalDateTime createdAt,
            List<PurchaseItemDto> items
    ) {}

    // Stock-Out
    public record StockOutItemRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            List<String> serialNumbers
    ) {}

    public record CreateStockOutRequest(
            @NotNull Long locationId,
            String reason,
            boolean confirmImmediately,
            @NotEmpty @Valid List<StockOutItemRequest> items
    ) {}

    public record StockOutItemDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            String trackingType,
            Integer quantity
    ) {}

    public record StockOutDto(
            Long id,
            String stockOutNumber,
            Long locationId,
            String locationName,
            LocalDateTime stockOutDate,
            String reason,
            TransactionStatus status,
            String createdByName,
            LocalDateTime createdAt,
            List<StockOutItemDto> items
    ) {}

    // Stock Transfer
    public record TransferItemRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            List<String> serialNumbers
    ) {}

    public record CreateTransferRequest(
            @NotNull Long sourceLocationId,
            @NotNull Long destinationLocationId,
            String notes,
            boolean confirmImmediately,
            @NotEmpty @Valid List<TransferItemRequest> items
    ) {}

    public record TransferItemDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            String trackingType,
            Integer quantity
    ) {}

    public record TransferDto(
            Long id,
            String transferNumber,
            Long sourceLocationId,
            String sourceLocationName,
            Long destinationLocationId,
            String destinationLocationName,
            LocalDateTime transferDate,
            TransactionStatus status,
            String notes,
            String createdByName,
            LocalDateTime createdAt,
            List<TransferItemDto> items
    ) {}

    // Stock Adjustment
    public record AdjustmentItemRequest(
            @NotNull Long productId,
            @NotNull Integer quantityChange,
            List<String> serialNumbers,
            String serialAction // SELL/DEFECTIVE/REMOVE for negative, ADD for positive
    ) {}

    public record CreateAdjustmentRequest(
            @NotNull Long locationId,
            @NotBlank String reason,
            boolean confirmImmediately,
            @NotEmpty @Valid List<AdjustmentItemRequest> items
    ) {}

    public record AdjustmentItemDto(
            Long id,
            Long productId,
            String productName,
            String sku,
            String trackingType,
            Integer quantityChange
    ) {}

    public record AdjustmentDto(
            Long id,
            String adjustmentNumber,
            Long locationId,
            String locationName,
            LocalDateTime adjustmentDate,
            String reason,
            TransactionStatus status,
            String createdByName,
            LocalDateTime createdAt,
            List<AdjustmentItemDto> items
    ) {}
}
