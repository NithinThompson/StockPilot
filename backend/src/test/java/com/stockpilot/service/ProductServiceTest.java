package com.stockpilot.service;

import com.stockpilot.dto.ProductDtos.BarcodeRequest;
import com.stockpilot.dto.ProductDtos.ProductRequest;
import com.stockpilot.entity.*;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private BrandRepository brandRepository;
    @Mock private ProductBarcodeRepository barcodeRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private ProductSerialRepository serialRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(
                productRepository, categoryRepository, brandRepository,
                barcodeRepository, inventoryRepository, serialRepository);
    }

    @Test
    void createProduct_success() {
        Category cat = new Category();
        cat.setId(1L);
        cat.setCategoryName("Televisions");

        when(productRepository.existsBySkuIgnoreCase("TV-SAM-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });
        when(inventoryRepository.findByProductId(10L)).thenReturn(List.of());
        when(barcodeRepository.findByProductId(10L)).thenReturn(List.of());

        ProductRequest req = new ProductRequest(
                "Samsung Smart TV", "tv-sam-001", 1L, null, "CU7700", "4K TV",
                new BigDecimal("30000.00"), new BigDecimal("42000.00"), 5, TrackingType.SERIALIZED, true);

        var result = productService.createProduct(req);
        assertEquals("TV-SAM-001", result.sku());
        assertEquals("Samsung Smart TV", result.productName());
        assertEquals(TrackingType.SERIALIZED, result.trackingType());
    }

    @Test
    void createProduct_duplicateSku_throwsConflict() {
        when(productRepository.existsBySkuIgnoreCase("TV-SAM-001")).thenReturn(true);

        ProductRequest req = new ProductRequest(
                "Samsung Smart TV", "TV-SAM-001", 1L, null, null, null,
                new BigDecimal("30000.00"), new BigDecimal("42000.00"), 5, TrackingType.SERIALIZED, true);

        assertThrows(ConflictException.class, () -> productService.createProduct(req));
        verify(productRepository, never()).save(any());
    }

    @Test
    void registerBarcode_duplicate_throwsConflict() {
        when(barcodeRepository.existsByBarcodeValueIgnoreCase("8901234567890")).thenReturn(true);
        BarcodeRequest req = new BarcodeRequest(1L, "8901234567890", "EAN_13");
        assertThrows(ConflictException.class, () -> productService.registerBarcode(req));
    }
}
