package com.stockpilot.service;

import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class StockOutService {

    private final StockOutRepository stockOutRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final ProductSerialRepository serialRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    public StockOutService(
            StockOutRepository stockOutRepository,
            LocationRepository locationRepository,
            ProductRepository productRepository,
            ProductSerialRepository serialRepository,
            InventoryService inventoryService,
            CurrentUserService currentUserService) {
        this.stockOutRepository = stockOutRepository;
        this.locationRepository = locationRepository;
        this.productRepository = productRepository;
        this.serialRepository = serialRepository;
        this.inventoryService = inventoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<StockOutDto> list() {
        return stockOutRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public StockOutDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public StockOutDto create(CreateStockOutRequest req) {
        Location location = locationRepository.findById(req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        if (!Boolean.TRUE.equals(location.getActive())) {
            throw new BadRequestException("INACTIVE_LOCATION", "Selected location is inactive.");
        }
        User user = currentUserService.getCurrentUser();

        StockOut stockOut = new StockOut();
        stockOut.setStockOutNumber(generateNumber("SO"));
        stockOut.setLocation(location);
        stockOut.setStockOutDate(LocalDateTime.now());
        stockOut.setReason(req.reason());
        stockOut.setStatus(TransactionStatus.DRAFT);
        stockOut.setCreatedBy(user);

        Map<Long, List<String>> serialsByProduct = new HashMap<>();
        for (StockOutItemRequest itemReq : req.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.productId()));
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BadRequestException("INACTIVE_PRODUCT", "Cannot stock-out inactive product: " + product.getProductName());
            }
            StockOutItem item = new StockOutItem();
            item.setStockOut(stockOut);
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            stockOut.getItems().add(item);

            if (itemReq.serialNumbers() != null && !itemReq.serialNumbers().isEmpty()) {
                serialsByProduct.put(product.getId(), inventoryService.cleanSerials(itemReq.serialNumbers()));
            }
        }
        stockOut = stockOutRepository.save(stockOut);

        if (req.confirmImmediately()) {
            return confirmInternal(stockOut, serialsByProduct, user);
        }
        return toDto(stockOut);
    }

    @Transactional
    public StockOutDto confirm(Long id, ConfirmPurchaseRequest req) {
        StockOut stockOut = find(id);
        Map<Long, List<String>> map = new HashMap<>();
        if (req != null && req.itemSerials() != null) {
            for (ItemSerials is : req.itemSerials()) {
                map.put(is.productId(), inventoryService.cleanSerials(is.serialNumbers()));
            }
        }
        return confirmInternal(stockOut, map, currentUserService.getCurrentUser());
    }

    private StockOutDto confirmInternal(StockOut stockOut, Map<Long, List<String>> serialsByProduct, User user) {
        if (stockOut.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT stock-out records can be confirmed.");
        }
        Location location = stockOut.getLocation();

        for (StockOutItem item : stockOut.getItems()) {
            Product product = item.getProduct();
            if (product.getTrackingType() == TrackingType.SERIALIZED) {
                List<String> serials = serialsByProduct.getOrDefault(product.getId(), List.of());
                if (serials.size() != item.getQuantity()) {
                    throw new BadRequestException("SERIAL_COUNT_MISMATCH",
                            "Serialized product '" + product.getProductName() + "' requires exactly "
                                    + item.getQuantity() + " serial number(s).");
                }
                for (String sn : serials) {
                    ProductSerial ps = serialRepository.findBySerialNumberIgnoreCase(sn)
                            .orElseThrow(() -> new ResourceNotFoundException("Serial number not found: " + sn));
                    if (!ps.getProduct().getId().equals(product.getId())) {
                        throw new BadRequestException("SERIAL_PRODUCT_MISMATCH",
                                "Serial " + sn + " does not belong to " + product.getProductName());
                    }
                    if (ps.getStatus() != SerialStatus.AVAILABLE) {
                        throw new BadRequestException("SERIAL_UNAVAILABLE",
                                "Serial " + sn + " is not AVAILABLE (status: " + ps.getStatus() + ")");
                    }
                    if (ps.getLocation() == null || !ps.getLocation().getId().equals(location.getId())) {
                        throw new BadRequestException("SERIAL_WRONG_LOCATION",
                                "Serial " + sn + " is not located at " + location.getLocationName());
                    }
                    // Per DATABASE_SCHEMA.md §4.11: when sold, location becomes NULL and status becomes SOLD
                    ps.setLocation(null);
                    ps.setStatus(SerialStatus.SOLD);
                    serialRepository.save(ps);

                    inventoryService.recordMovement(product, ps, location, null, MovementType.STOCK_OUT,
                            ReferenceType.STOCK_OUT.name(), stockOut.getId(), -1, user,
                            stockOut.getReason() != null ? stockOut.getReason() : "Stock-Out " + stockOut.getStockOutNumber());
                }
                Inventory inv = inventoryService.getOrCreateForUpdate(product, location);
                inventoryService.syncSerializedQuantity(inv, product.getId(), location.getId());
            } else {
                inventoryService.adjustQuantity(product, location, -item.getQuantity());
                inventoryService.recordMovement(product, null, location, null, MovementType.STOCK_OUT,
                        ReferenceType.STOCK_OUT.name(), stockOut.getId(), -item.getQuantity(), user,
                        stockOut.getReason() != null ? stockOut.getReason() : "Stock-Out " + stockOut.getStockOutNumber());
            }
        }

        stockOut.setStatus(TransactionStatus.CONFIRMED);
        return toDto(stockOutRepository.save(stockOut));
    }

    @Transactional
    public StockOutDto cancel(Long id) {
        StockOut so = find(id);
        if (so.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT stock-outs can be cancelled.");
        }
        so.setStatus(TransactionStatus.CANCELLED);
        return toDto(stockOutRepository.save(so));
    }

    private StockOut find(Long id) {
        return stockOutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock-out not found: " + id));
    }

    private String generateNumber(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String suffix = String.valueOf(100 + new Random().nextInt(900));
        return prefix + "-" + ts + "-" + suffix;
    }

    public StockOutDto toDto(StockOut s) {
        List<StockOutItemDto> items = s.getItems().stream()
                .map(i -> new StockOutItemDto(i.getId(), i.getProduct().getId(), i.getProduct().getProductName(),
                        i.getProduct().getSku(), i.getProduct().getTrackingType().name(), i.getQuantity()))
                .toList();
        return new StockOutDto(
                s.getId(), s.getStockOutNumber(), s.getLocation().getId(), s.getLocation().getLocationName(),
                s.getStockOutDate(), s.getReason(), s.getStatus(), s.getCreatedBy().getFullName(), s.getCreatedAt(), items);
    }
}
