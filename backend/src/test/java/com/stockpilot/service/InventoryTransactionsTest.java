package com.stockpilot.service;

import com.stockpilot.dto.TransactionDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryTransactionsTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private ProductRepository productRepository;
    @Mock private LocationRepository locationRepository;
    @Mock private ProductSerialRepository serialRepository;
    @Mock private StockMovementRepository movementRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private StockTransferRepository transferRepository;

    @InjectMocks private InventoryService inventoryService;

    @Test
    void adjustQuantity_preventsNegativeStock() {
        Product p = new Product();
        p.setId(1L);
        p.setProductName("USB Cable");
        Location loc = new Location();
        loc.setId(2L);
        loc.setLocationName("Retail Shop A");

        Inventory inv = new Inventory();
        inv.setProduct(p);
        inv.setLocation(loc);
        inv.setQuantity(3);

        when(inventoryRepository.findByProductIdAndLocationIdForUpdate(1L, 2L)).thenReturn(Optional.of(inv));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> inventoryService.adjustQuantity(p, loc, -5));
        assertEquals("INSUFFICIENT_STOCK", ex.getErrorCode());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void transfer_sameSourceAndDestination_rejected() {
        StockTransferService transferService = new StockTransferService(
                transferRepository, locationRepository, productRepository,
                serialRepository, inventoryService, currentUserService);

        CreateTransferRequest req = new CreateTransferRequest(
                1L, 1L, "Invalid", true,
                List.of(new TransferItemRequest(10L, 2, List.of())));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> transferService.create(req));
        assertEquals("SAME_LOCATION", ex.getErrorCode());
    }
}
