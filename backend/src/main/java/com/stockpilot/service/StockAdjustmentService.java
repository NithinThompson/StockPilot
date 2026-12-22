package com.stockpilot.service;

import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class StockAdjustmentService {

    private final StockAdjustmentRepository adjustmentRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final ProductSerialRepository serialRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    public StockAdjustmentService(
            StockAdjustmentRepository adjustmentRepository,
            LocationRepository locationRepository,
            ProductRepository productRepository,
            ProductSerialRepository serialRepository,
            InventoryService inventoryService,
            CurrentUserService currentUserService) {
        this.adjustmentRepository = adjustmentRepository;
        this.locationRepository = locationRepository;
        this.productRepository = productRepository;
        this.serialRepository = serialRepository;
        this.inventoryService = inventoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<AdjustmentDto> list() {
        return adjustmentRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AdjustmentDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public AdjustmentDto create(CreateAdjustmentRequest req) {
        Location location = locationRepository.findById(req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        User user = currentUserService.getCurrentUser();

        StockAdjustment adj = new StockAdjustment();
        adj.setAdjustmentNumber(generateNumber("ADJ"));
        adj.setLocation(location);
        adj.setAdjustmentDate(LocalDateTime.now());
        adj.setReason(req.reason().trim());
        adj.setStatus(TransactionStatus.DRAFT);
        adj.setCreatedBy(user);

        Map<Long, AdjustmentItemRequest> reqByProduct = new HashMap<>();
        for (AdjustmentItemRequest itemReq : req.items()) {
            if (itemReq.quantityChange() == 0) {
                throw new BadRequestException("ZERO_ADJUSTMENT", "Adjustment quantity change cannot be zero.");
            }
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.productId()));
            StockAdjustmentItem item = new StockAdjustmentItem();
            item.setAdjustment(adj);
            item.setProduct(product);
            item.setQuantityChange(itemReq.quantityChange());
            adj.getItems().add(item);
            reqByProduct.put(product.getId(), itemReq);
        }
        adj = adjustmentRepository.save(adj);

        if (req.confirmImmediately()) {
            return confirmInternal(adj, reqByProduct, user);
        }
        return toDto(adj);
    }

    private AdjustmentDto confirmInternal(StockAdjustment adj, Map<Long, AdjustmentItemRequest> reqByProduct, User user) {
        Location location = adj.getLocation();

        for (StockAdjustmentItem item : adj.getItems()) {
            Product product = item.getProduct();
            int delta = item.getQuantityChange();
            AdjustmentItemRequest itemReq = reqByProduct.get(product.getId());
            List<String> serials = itemReq != null ? inventoryService.cleanSerials(itemReq.serialNumbers()) : List.of();

            if (product.getTrackingType() == TrackingType.SERIALIZED) {
                int expected = Math.abs(delta);
                if (serials.size() != expected) {
                    throw new BadRequestException("SERIAL_COUNT_MISMATCH",
                            "Serialized product '" + product.getProductName() + "' requires " + expected + " serial number(s).");
                }
                if (delta > 0) {
                    for (String sn : serials) {
                        if (serialRepository.existsBySerialNumberIgnoreCase(sn)) {
                            throw new ConflictException("DUPLICATE_SERIAL", "Serial number already exists: " + sn);
                        }
                        ProductSerial ps = new ProductSerial();
                        ps.setProduct(product);
                        ps.setSerialNumber(sn);
                        ps.setLocation(location);
                        ps.setStatus(SerialStatus.AVAILABLE);
                        ps = serialRepository.save(ps);
                        inventoryService.recordMovement(product, ps, null, location, MovementType.ADJUSTMENT_IN,
                                ReferenceType.STOCK_ADJUSTMENT.name(), adj.getId(), 1, user, adj.getReason());
                    }
                } else {
                    for (String sn : serials) {
                        ProductSerial ps = serialRepository.findBySerialNumberIgnoreCase(sn)
                                .orElseThrow(() -> new ResourceNotFoundException("Serial number not found: " + sn));
                        if (!ps.getProduct().getId().equals(product.getId())) {
                            throw new BadRequestException("SERIAL_PRODUCT_MISMATCH", "Serial " + sn + " belongs to another product.");
                        }
                        if (ps.getStatus() != SerialStatus.AVAILABLE || ps.getLocation() == null || !ps.getLocation().getId().equals(location.getId())) {
                            throw new BadRequestException("SERIAL_UNAVAILABLE", "Serial " + sn + " is not AVAILABLE at " + location.getLocationName());
                        }
                        ps.setStatus(SerialStatus.DEFECTIVE);
                        serialRepository.save(ps);
                        inventoryService.recordMovement(product, ps, location, null, MovementType.ADJUSTMENT_OUT,
                                ReferenceType.STOCK_ADJUSTMENT.name(), adj.getId(), -1, user, adj.getReason());
                    }
                }
                Inventory inv = inventoryService.getOrCreateForUpdate(product, location);
                inventoryService.syncSerializedQuantity(inv, product.getId(), location.getId());
            } else {
                inventoryService.adjustQuantity(product, location, delta);
                inventoryService.recordMovement(
                        product, null,
                        delta < 0 ? location : null,
                        delta > 0 ? location : null,
                        delta > 0 ? MovementType.ADJUSTMENT_IN : MovementType.ADJUSTMENT_OUT,
                        ReferenceType.STOCK_ADJUSTMENT.name(), adj.getId(), delta, user, adj.getReason());
            }
        }

        adj.setStatus(TransactionStatus.CONFIRMED);
        return toDto(adjustmentRepository.save(adj));
    }

    private StockAdjustment find(Long id) {
        return adjustmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adjustment not found: " + id));
    }

    private String generateNumber(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String suffix = String.valueOf(100 + new Random().nextInt(900));
        return prefix + "-" + ts + "-" + suffix;
    }

    public AdjustmentDto toDto(StockAdjustment a) {
        List<AdjustmentItemDto> items = a.getItems().stream()
                .map(i -> new AdjustmentItemDto(i.getId(), i.getProduct().getId(), i.getProduct().getProductName(),
                        i.getProduct().getSku(), i.getProduct().getTrackingType().name(), i.getQuantityChange()))
                .toList();
        return new AdjustmentDto(
                a.getId(), a.getAdjustmentNumber(), a.getLocation().getId(), a.getLocation().getLocationName(),
                a.getAdjustmentDate(), a.getReason(), a.getStatus(), a.getCreatedBy().getFullName(), a.getCreatedAt(), items);
    }
}
