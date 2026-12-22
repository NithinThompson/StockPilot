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
public class StockTransferService {

    private final StockTransferRepository transferRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final ProductSerialRepository serialRepository;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    public StockTransferService(
            StockTransferRepository transferRepository,
            LocationRepository locationRepository,
            ProductRepository productRepository,
            ProductSerialRepository serialRepository,
            InventoryService inventoryService,
            CurrentUserService currentUserService) {
        this.transferRepository = transferRepository;
        this.locationRepository = locationRepository;
        this.productRepository = productRepository;
        this.serialRepository = serialRepository;
        this.inventoryService = inventoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<TransferDto> list() {
        return transferRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TransferDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public TransferDto create(CreateTransferRequest req) {
        if (req.sourceLocationId().equals(req.destinationLocationId())) {
            throw new BadRequestException("SAME_LOCATION", "Source and destination locations must be different.");
        }
        Location source = locationRepository.findById(req.sourceLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Source location not found"));
        Location dest = locationRepository.findById(req.destinationLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination location not found"));
        if (!Boolean.TRUE.equals(source.getActive()) || !Boolean.TRUE.equals(dest.getActive())) {
            throw new BadRequestException("INACTIVE_LOCATION", "Both source and destination locations must be active.");
        }
        User user = currentUserService.getCurrentUser();

        StockTransfer transfer = new StockTransfer();
        transfer.setTransferNumber(generateNumber("TR"));
        transfer.setSourceLocation(source);
        transfer.setDestinationLocation(dest);
        transfer.setTransferDate(LocalDateTime.now());
        transfer.setNotes(req.notes());
        transfer.setStatus(TransactionStatus.DRAFT);
        transfer.setCreatedBy(user);

        Map<Long, List<String>> serialsByProduct = new HashMap<>();
        for (TransferItemRequest itemReq : req.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.productId()));
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BadRequestException("INACTIVE_PRODUCT", "Cannot transfer inactive product: " + product.getProductName());
            }
            StockTransferItem item = new StockTransferItem();
            item.setTransfer(transfer);
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            transfer.getItems().add(item);

            if (itemReq.serialNumbers() != null && !itemReq.serialNumbers().isEmpty()) {
                serialsByProduct.put(product.getId(), inventoryService.cleanSerials(itemReq.serialNumbers()));
            }
        }
        transfer = transferRepository.save(transfer);

        if (req.confirmImmediately()) {
            return confirmInternal(transfer, serialsByProduct, user);
        }
        return toDto(transfer);
    }

    @Transactional
    public TransferDto confirm(Long id, ConfirmPurchaseRequest req) {
        StockTransfer transfer = find(id);
        Map<Long, List<String>> map = new HashMap<>();
        if (req != null && req.itemSerials() != null) {
            for (ItemSerials is : req.itemSerials()) {
                map.put(is.productId(), inventoryService.cleanSerials(is.serialNumbers()));
            }
        }
        return confirmInternal(transfer, map, currentUserService.getCurrentUser());
    }

    private TransferDto confirmInternal(StockTransfer transfer, Map<Long, List<String>> serialsByProduct, User user) {
        if (transfer.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT transfers can be confirmed.");
        }
        Location source = transfer.getSourceLocation();
        Location dest = transfer.getDestinationLocation();

        for (StockTransferItem item : transfer.getItems()) {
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
                                "Serial " + sn + " is not AVAILABLE.");
                    }
                    if (ps.getLocation() == null || !ps.getLocation().getId().equals(source.getId())) {
                        throw new BadRequestException("SERIAL_WRONG_LOCATION",
                                "Serial " + sn + " is not at source location " + source.getLocationName());
                    }
                    ps.setLocation(dest);
                    serialRepository.save(ps);

                    inventoryService.recordMovement(product, ps, source, dest, MovementType.TRANSFER_OUT,
                            ReferenceType.STOCK_TRANSFER.name(), transfer.getId(), -1, user,
                            "Transfer " + transfer.getTransferNumber() + " to " + dest.getLocationName());
                    inventoryService.recordMovement(product, ps, source, dest, MovementType.TRANSFER_IN,
                            ReferenceType.STOCK_TRANSFER.name(), transfer.getId(), 1, user,
                            "Transfer " + transfer.getTransferNumber() + " from " + source.getLocationName());
                }
                Inventory srcInv = inventoryService.getOrCreateForUpdate(product, source);
                Inventory dstInv = inventoryService.getOrCreateForUpdate(product, dest);
                inventoryService.syncSerializedQuantity(srcInv, product.getId(), source.getId());
                inventoryService.syncSerializedQuantity(dstInv, product.getId(), dest.getId());
            } else {
                // Consistent lock order by location ID prevents deadlocks
                if (source.getId() < dest.getId()) {
                    inventoryService.adjustQuantity(product, source, -item.getQuantity());
                    inventoryService.adjustQuantity(product, dest, item.getQuantity());
                } else {
                    inventoryService.getOrCreateForUpdate(product, dest);
                    inventoryService.adjustQuantity(product, source, -item.getQuantity());
                    inventoryService.adjustQuantity(product, dest, item.getQuantity());
                }
                inventoryService.recordMovement(product, null, source, dest, MovementType.TRANSFER_OUT,
                        ReferenceType.STOCK_TRANSFER.name(), transfer.getId(), -item.getQuantity(), user,
                        "Transfer " + transfer.getTransferNumber() + " to " + dest.getLocationName());
                inventoryService.recordMovement(product, null, source, dest, MovementType.TRANSFER_IN,
                        ReferenceType.STOCK_TRANSFER.name(), transfer.getId(), item.getQuantity(), user,
                        "Transfer " + transfer.getTransferNumber() + " from " + source.getLocationName());
            }
        }

        transfer.setStatus(TransactionStatus.CONFIRMED);
        return toDto(transferRepository.save(transfer));
    }

    @Transactional
    public TransferDto cancel(Long id) {
        StockTransfer t = find(id);
        if (t.getStatus() != TransactionStatus.DRAFT) {
            throw new BadRequestException("INVALID_STATUS", "Only DRAFT transfers can be cancelled.");
        }
        t.setStatus(TransactionStatus.CANCELLED);
        return toDto(transferRepository.save(t));
    }

    private StockTransfer find(Long id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found: " + id));
    }

    private String generateNumber(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String suffix = String.valueOf(100 + new Random().nextInt(900));
        return prefix + "-" + ts + "-" + suffix;
    }

    public TransferDto toDto(StockTransfer t) {
        List<TransferItemDto> items = t.getItems().stream()
                .map(i -> new TransferItemDto(i.getId(), i.getProduct().getId(), i.getProduct().getProductName(),
                        i.getProduct().getSku(), i.getProduct().getTrackingType().name(), i.getQuantity()))
                .toList();
        return new TransferDto(
                t.getId(), t.getTransferNumber(),
                t.getSourceLocation().getId(), t.getSourceLocation().getLocationName(),
                t.getDestinationLocation().getId(), t.getDestinationLocation().getLocationName(),
                t.getTransferDate(), t.getStatus(), t.getNotes(),
                t.getCreatedBy().getFullName(), t.getCreatedAt(), items);
    }
}
