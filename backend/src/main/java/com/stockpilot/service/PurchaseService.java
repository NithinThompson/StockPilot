package com.stockpilot.service;

import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final ProductSerialRepository serialRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            SupplierRepository supplierRepository,
            LocationRepository locationRepository,
            ProductRepository productRepository,
            ProductSerialRepository serialRepository,
            InventoryService inventoryService,
            CurrentUserService currentUserService) {
        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.locationRepository = locationRepository;
        this.productRepository = productRepository;
        this.serialRepository = serialRepository;
        this.inventoryService = inventoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<PurchaseDto> list() {
        return purchaseRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PurchaseDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public PurchaseDto create(CreatePurchaseRequest req) {
        Supplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        Location location = locationRepository.findById(req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        if (!Boolean.TRUE.equals(location.getActive())) {
            throw new BadRequestException("INACTIVE_LOCATION", "Selected location is inactive.");
        }
        User user = currentUserService.getCurrentUser();

        Purchase purchase = new Purchase();
        purchase.setPurchaseNumber(generateNumber("PO"));
        purchase.setSupplier(supplier);
        purchase.setLocation(location);
        purchase.setPurchaseDate(LocalDateTime.now());
        purchase.setStatus(TransactionStatus.DRAFT);
        purchase.setCreatedBy(user);

        BigDecimal total = BigDecimal.ZERO;
        Map<Long, List<String>> serialsByProduct = new HashMap<>();

        for (PurchaseItemRequest itemReq : req.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.productId()));
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BadRequestException("INACTIVE_PRODUCT", "Cannot purchase inactive product: " + product.getProductName());
            }
            BigDecimal subtotal = itemReq.unitPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(subtotal);

            PurchaseItem item = new PurchaseItem();
            item.setPurchase(purchase);
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(itemReq.unitPrice());
            item.setSubtotal(subtotal);
            purchase.getItems().add(item);

            if (itemReq.serialNumbers() != null && !itemReq.serialNumbers().isEmpty()) {
                serialsByProduct.put(product.getId(), inventoryService.cleanSerials(itemReq.serialNumbers()));
            }
        }
        purchase.setTotalAmount(total);
        purchase = purchaseRepository.save(purchase);

        if (req.confirmImmediately()) {
            return confirmInternal(purchase, serialsByProduct, user);
        }
        return toDto(purchase);
    }

    @Transactional
    public PurchaseDto confirm(Long id, ConfirmPurchaseRequest req) {
        Purchase purchase = find(id);
        Map<Long, List<String>> map = new HashMap<>();
        if (req != null && req.itemSerials() != null) {
            for (ItemSerials is : req.itemSerials()) {
                map.put(is.productId(), inventoryService.cleanSerials(is.serialNumbers()));
            }
        }
        return confirmInternal(purchase, map, currentUserService.getCurrentUser());
    }

    private PurchaseDto confirmInternal(Purchase purchase, Map<Long, List<String>> serialsByProduct, User user) {
        if (purchase.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT purchases can be confirmed.");
        }
        Location location = purchase.getLocation();

        for (PurchaseItem item : purchase.getItems()) {
            Product product = item.getProduct();
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BadRequestException("INACTIVE_PRODUCT", "Product is inactive: " + product.getProductName());
            }

            if (product.getTrackingType() == TrackingType.SERIALIZED) {
                List<String> serials = serialsByProduct.getOrDefault(product.getId(), List.of());
                if (serials.size() != item.getQuantity()) {
                    throw new BadRequestException("SERIAL_COUNT_MISMATCH",
                            "Serialized product '" + product.getProductName() + "' requires exactly "
                                    + item.getQuantity() + " serial number(s), got " + serials.size());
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

                    inventoryService.recordMovement(product, ps, null, location, MovementType.PURCHASE,
                            ReferenceType.PURCHASE.name(), purchase.getId(), 1, user,
                            "Purchase " + purchase.getPurchaseNumber());
                }
                Inventory inv = inventoryService.getOrCreateForUpdate(product, location);
                inventoryService.syncSerializedQuantity(inv, product.getId(), location.getId());
            } else {
                inventoryService.adjustQuantity(product, location, item.getQuantity());
                inventoryService.recordMovement(product, null, null, location, MovementType.PURCHASE,
                        ReferenceType.PURCHASE.name(), purchase.getId(), item.getQuantity(), user,
                        "Purchase " + purchase.getPurchaseNumber());
            }
        }

        purchase.setStatus(TransactionStatus.CONFIRMED);
        return toDto(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseDto cancel(Long id) {
        Purchase purchase = find(id);
        if (purchase.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT purchases can be cancelled.");
        }
        purchase.setStatus(TransactionStatus.CANCELLED);
        return toDto(purchaseRepository.save(purchase));
    }

    private Purchase find(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found: " + id));
    }

    private String generateNumber(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String suffix = String.valueOf(100 + new Random().nextInt(900));
        return prefix + "-" + ts + "-" + suffix;
    }

    public PurchaseDto toDto(Purchase p) {
        List<PurchaseItemDto> items = p.getItems().stream()
                .map(i -> new PurchaseItemDto(
                        i.getId(), i.getProduct().getId(), i.getProduct().getProductName(),
                        i.getProduct().getSku(), i.getProduct().getTrackingType().name(),
                        i.getQuantity(), i.getUnitPrice(), i.getSubtotal()))
                .toList();
        return new PurchaseDto(
                p.getId(), p.getPurchaseNumber(), p.getSupplier().getId(), p.getSupplier().getSupplierName(),
                p.getLocation().getId(), p.getLocation().getLocationName(), p.getPurchaseDate(),
                p.getStatus(), p.getTotalAmount(), p.getCreatedBy().getFullName(), p.getCreatedAt(), items);
    }
}
