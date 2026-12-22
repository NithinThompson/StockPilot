package com.stockpilot.service;

import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;
    private final ProductSerialRepository serialRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserService currentUserService;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            LocationRepository locationRepository,
            ProductSerialRepository serialRepository,
            StockMovementRepository movementRepository,
            CurrentUserService currentUserService) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.serialRepository = serialRepository;
        this.movementRepository = movementRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<InventoryRowDto> listInventory(Long locationId, Long categoryId, String q) {
        return inventoryRepository.findDetailed(locationId, categoryId, q == null ? "" : q.trim()).stream()
                .map(this::toRowDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryRowDto> getByLocation(Long locationId) {
        return listInventory(locationId, null, null);
    }

    @Transactional(readOnly = true)
    public List<InventoryRowDto> getByProduct(Long productId) {
        return inventoryRepository.findByProductId(productId).stream()
                .map(this::toRowDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryRowDto> getLowStock(Long locationId) {
        return listInventory(locationId, null, null).stream()
                .filter(InventoryRowDto::lowStock)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageDto<MovementDto> getMovements(Long productId, Long locationId, int page, int size) {
        Page<StockMovement> result = movementRepository.findMovements(
                productId, locationId, PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100)));
        List<MovementDto> items = result.getContent().stream().map(this::toMovementDto).toList();
        return new PageDto<>(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public SerialDto lookupSerial(String serialNumber) {
        ProductSerial s = serialRepository.findBySerialNumberIgnoreCase(serialNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Serial number not found: " + serialNumber));
        return new SerialDto(
                s.getId(), s.getProduct().getId(), s.getProduct().getProductName(), s.getProduct().getSku(),
                s.getSerialNumber(), s.getLocation() != null ? s.getLocation().getId() : null,
                s.getLocation() != null ? s.getLocation().getLocationName() : null,
                s.getStatus(), s.getCreatedAt(), s.getUpdatedAt());
    }

    @Transactional
    public InventoryRowDto recordOpeningStock(OpeningStockRequest req) {
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BadRequestException("INACTIVE_PRODUCT", "Cannot record opening stock for an inactive product.");
        }
        Location location = locationRepository.findById(req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        if (!Boolean.TRUE.equals(location.getActive())) {
            throw new BadRequestException("INACTIVE_LOCATION", "Cannot record opening stock for an inactive location.");
        }
        User user = currentUserService.getCurrentUser();

        if (product.getTrackingType() == TrackingType.SERIALIZED) {
            List<String> serials = cleanSerials(req.serialNumbers());
            if (serials.size() != req.quantity()) {
                throw new BadRequestException("SERIAL_COUNT_MISMATCH",
                        "Expected " + req.quantity() + " serial numbers for serialized product, got " + serials.size());
            }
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
                recordMovement(product, ps, null, location, MovementType.OPENING_STOCK,
                        ReferenceType.OPENING_STOCK.name(), ps.getId(), 1, user, req.notes());
            }
            Inventory inv = getOrCreateForUpdate(product, location);
            syncSerializedQuantity(inv, product.getId(), location.getId());
            return toRowDto(inv);
        }

        Inventory inv = adjustQuantity(product, location, req.quantity());
        recordMovement(product, null, null, location, MovementType.OPENING_STOCK,
                ReferenceType.OPENING_STOCK.name(), inv.getId(), req.quantity(), user, req.notes());
        return toRowDto(inv);
    }

    /**
     * Pessimistically locks (or creates) the inventory balance row for (product, location).
     */
    public Inventory getOrCreateForUpdate(Product product, Location location) {
        return inventoryRepository.findByProductIdAndLocationIdForUpdate(product.getId(), location.getId())
                .orElseGet(() -> {
                    Inventory created = new Inventory();
                    created.setProduct(product);
                    created.setLocation(location);
                    created.setQuantity(0);
                    return inventoryRepository.saveAndFlush(created);
                });
    }

    public Inventory adjustQuantity(Product product, Location location, int delta) {
        Inventory inv = getOrCreateForUpdate(product, location);
        int next = inv.getQuantity() + delta;
        if (next < 0) {
            throw new BadRequestException("INSUFFICIENT_STOCK",
                    "Insufficient stock for " + product.getProductName() + " at " + location.getLocationName()
                            + ". Available: " + inv.getQuantity() + ", requested change: " + delta);
        }
        inv.setQuantity(next);
        return inventoryRepository.save(inv);
    }

    public void syncSerializedQuantity(Inventory inv, Long productId, Long locationId) {
        long count = serialRepository.countByProductIdAndLocationIdAndStatus(productId, locationId, SerialStatus.AVAILABLE);
        inv.setQuantity((int) count);
        inventoryRepository.save(inv);
    }

    public void recordMovement(
            Product product,
            ProductSerial serial,
            Location source,
            Location dest,
            MovementType movementType,
            String referenceType,
            Long referenceId,
            int quantityChange,
            User user,
            String notes) {
        StockMovement m = new StockMovement();
        m.setProduct(product);
        m.setSerial(serial);
        m.setSourceLocation(source);
        m.setDestinationLocation(dest);
        m.setMovementType(movementType);
        m.setReferenceType(referenceType);
        m.setReferenceId(referenceId);
        m.setQuantityChange(quantityChange);
        m.setCreatedBy(user);
        m.setNotes(notes);
        movementRepository.save(m);
    }

    public List<String> cleanSerials(List<String> input) {
        if (input == null) return List.of();
        Set<String> seen = new HashSet<>();
        List<String> result = new java.util.ArrayList<>();
        for (String raw : input) {
            if (raw == null || raw.isBlank()) continue;
            String trimmed = raw.trim();
            if (!seen.add(trimmed.toUpperCase())) {
                throw new BadRequestException("DUPLICATE_SERIAL_IN_REQUEST", "Duplicate serial number in request: " + trimmed);
            }
            result.add(trimmed);
        }
        return result;
    }

    public InventoryRowDto toRowDto(Inventory i) {
        Product p = i.getProduct();
        Location l = i.getLocation();
        boolean lowStock = i.getQuantity() <= p.getMinimumStockLevel();
        return new InventoryRowDto(
                i.getId(), p.getId(), p.getProductName(), p.getSku(),
                p.getCategory().getId(), p.getCategory().getCategoryName(),
                p.getBrand() != null ? p.getBrand().getBrandName() : null,
                p.getTrackingType(), p.getMinimumStockLevel(),
                l.getId(), l.getLocationName(), l.getLocationCode(), l.getLocationType().name(),
                i.getQuantity(), lowStock, i.getUpdatedAt()
        );
    }

    public MovementDto toMovementDto(StockMovement m) {
        return new MovementDto(
                m.getId(),
                m.getProduct().getId(),
                m.getProduct().getProductName(),
                m.getProduct().getSku(),
                m.getSerial() != null ? m.getSerial().getId() : null,
                m.getSerial() != null ? m.getSerial().getSerialNumber() : null,
                m.getSourceLocation() != null ? m.getSourceLocation().getId() : null,
                m.getSourceLocation() != null ? m.getSourceLocation().getLocationName() : null,
                m.getDestinationLocation() != null ? m.getDestinationLocation().getId() : null,
                m.getDestinationLocation() != null ? m.getDestinationLocation().getLocationName() : null,
                m.getMovementType(),
                m.getReferenceType(),
                m.getReferenceId(),
                m.getQuantityChange(),
                m.getCreatedBy().getFullName(),
                m.getMovementDate(),
                m.getNotes()
        );
    }
}
