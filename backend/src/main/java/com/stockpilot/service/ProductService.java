package com.stockpilot.service;

import com.stockpilot.dto.ProductDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.BadRequestException;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductBarcodeRepository barcodeRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductSerialRepository serialRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductBarcodeRepository barcodeRepository,
            InventoryRepository inventoryRepository,
            ProductSerialRepository serialRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.barcodeRepository = barcodeRepository;
        this.inventoryRepository = inventoryRepository;
        this.serialRepository = serialRepository;
    }

    @Transactional(readOnly = true)
    public PageDto<ProductDto> searchProducts(
            String q, Long categoryId, Long brandId, TrackingType trackingType, Boolean active, int page, int size) {
        Page<Product> result = productRepository.searchProducts(
                q == null ? "" : q.trim(),
                categoryId,
                brandId,
                trackingType,
                active,
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        List<ProductDto> items = result.getContent().stream().map(this::toSummaryDto).toList();
        return new PageDto<>(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductDto getProduct(Long id) {
        Product p = findProduct(id);
        return toDetailedDto(p);
    }

    @Transactional
    public ProductDto createProduct(ProductRequest req) {
        String sku = req.sku().trim().toUpperCase();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("DUPLICATE_SKU", "SKU already exists: " + sku);
        }
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Brand brand = req.brandId() != null
                ? brandRepository.findById(req.brandId()).orElseThrow(() -> new ResourceNotFoundException("Brand not found"))
                : null;

        Product p = new Product();
        p.setProductName(req.productName().trim());
        p.setSku(sku);
        p.setCategory(category);
        p.setBrand(brand);
        p.setModel(req.model());
        p.setDescription(req.description());
        p.setPurchasePrice(req.purchasePrice());
        p.setSellingPrice(req.sellingPrice());
        p.setMinimumStockLevel(req.minimumStockLevel());
        p.setTrackingType(req.trackingType());
        p.setActive(req.active() == null || req.active());
        p = productRepository.save(p);
        return toDetailedDto(p);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductRequest req) {
        Product p = findProduct(id);
        String sku = req.sku().trim().toUpperCase();
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new ConflictException("DUPLICATE_SKU", "SKU already exists: " + sku);
        }
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Brand brand = req.brandId() != null
                ? brandRepository.findById(req.brandId()).orElseThrow(() -> new ResourceNotFoundException("Brand not found"))
                : null;

        if (p.getTrackingType() != req.trackingType()) {
            long stock = inventoryRepository.sumQuantityByProductId(id);
            if (stock > 0 || !serialRepository.findByProductIdOrderByCreatedAtDesc(id).isEmpty()) {
                throw new BadRequestException("TRACKING_TYPE_LOCKED",
                        "Cannot change tracking type for a product that already has inventory or serial history.");
            }
            p.setTrackingType(req.trackingType());
        }

        p.setProductName(req.productName().trim());
        p.setSku(sku);
        p.setCategory(category);
        p.setBrand(brand);
        p.setModel(req.model());
        p.setDescription(req.description());
        p.setPurchasePrice(req.purchasePrice());
        p.setSellingPrice(req.sellingPrice());
        p.setMinimumStockLevel(req.minimumStockLevel());
        if (req.active() != null) p.setActive(req.active());
        p = productRepository.save(p);
        return toDetailedDto(p);
    }

    @Transactional
    public ProductDto updateStatus(Long id, boolean active) {
        Product p = findProduct(id);
        p.setActive(active);
        return toDetailedDto(productRepository.save(p));
    }

    // Barcodes
    @Transactional
    public BarcodeDto registerBarcode(BarcodeRequest req) {
        String value = req.barcodeValue().trim();
        if (barcodeRepository.existsByBarcodeValueIgnoreCase(value)) {
            throw new ConflictException("DUPLICATE_BARCODE", "Barcode is already assigned: " + value);
        }
        Product product = findProduct(req.productId());
        ProductBarcode pb = new ProductBarcode();
        pb.setProduct(product);
        pb.setBarcodeValue(value);
        pb.setBarcodeType(req.barcodeType().trim().toUpperCase());
        pb = barcodeRepository.save(pb);
        return toBarcodeDto(pb);
    }

    @Transactional(readOnly = true)
    public List<BarcodeDto> getProductBarcodes(Long productId) {
        findProduct(productId);
        return barcodeRepository.findByProductId(productId).stream().map(this::toBarcodeDto).toList();
    }

    @Transactional
    public void deleteBarcode(Long barcodeId) {
        ProductBarcode pb = barcodeRepository.findById(barcodeId)
                .orElseThrow(() -> new ResourceNotFoundException("Barcode not found"));
        barcodeRepository.delete(pb);
    }

    @Transactional(readOnly = true)
    public BarcodeLookupDto lookupBarcode(String value, Long locationId) {
        String trimmed = value.trim();
        ProductBarcode pb = barcodeRepository.findByBarcodeValueIgnoreCase(trimmed)
                .orElseThrow(() -> new ResourceNotFoundException("No product found for barcode: " + trimmed));
        ProductDto productDto = toDetailedDto(pb.getProduct());
        List<SerialDto> availableSerials = List.of();
        if (pb.getProduct().getTrackingType() == TrackingType.SERIALIZED) {
            List<ProductSerial> serials = locationId != null
                    ? serialRepository.findByProductIdAndLocationIdAndStatus(pb.getProduct().getId(), locationId, SerialStatus.AVAILABLE)
                    : serialRepository.findByProductIdOrderByCreatedAtDesc(pb.getProduct().getId()).stream()
                        .filter(s -> s.getStatus() == SerialStatus.AVAILABLE).toList();
            availableSerials = serials.stream().map(this::toSerialDto).toList();
        }
        return new BarcodeLookupDto(toBarcodeDto(pb), productDto, availableSerials);
    }

    @Transactional(readOnly = true)
    public List<SerialDto> getProductSerials(Long productId, Long locationId, SerialStatus status) {
        findProduct(productId);
        List<ProductSerial> serials;
        if (locationId != null && status != null) {
            serials = serialRepository.findByProductIdAndLocationIdAndStatus(productId, locationId, status);
        } else {
            serials = serialRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                    .filter(s -> (locationId == null || (s.getLocation() != null && locationId.equals(s.getLocation().getId())))
                            && (status == null || s.getStatus() == status))
                    .toList();
        }
        return serials.stream().map(this::toSerialDto).toList();
    }

    public Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    public BarcodeDto toBarcodeDto(ProductBarcode pb) {
        return new BarcodeDto(pb.getId(), pb.getProduct().getId(), pb.getBarcodeValue(), pb.getBarcodeType(), pb.getCreatedAt());
    }

    public SerialDto toSerialDto(ProductSerial s) {
        return new SerialDto(
                s.getId(),
                s.getProduct().getId(),
                s.getProduct().getProductName(),
                s.getProduct().getSku(),
                s.getSerialNumber(),
                s.getLocation() != null ? s.getLocation().getId() : null,
                s.getLocation() != null ? s.getLocation().getLocationName() : null,
                s.getStatus(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }

    public ProductDto toSummaryDto(Product p) {
        long total = inventoryRepository.sumQuantityByProductId(p.getId());
        List<BarcodeDto> barcodes = barcodeRepository.findByProductId(p.getId()).stream().map(this::toBarcodeDto).toList();
        return new ProductDto(
                p.getId(), p.getProductName(), p.getSku(),
                p.getCategory().getId(), p.getCategory().getCategoryName(),
                p.getBrand() != null ? p.getBrand().getId() : null,
                p.getBrand() != null ? p.getBrand().getBrandName() : null,
                p.getModel(), p.getDescription(),
                p.getPurchasePrice(), p.getSellingPrice(),
                p.getMinimumStockLevel(), p.getTrackingType(), p.getActive(),
                total, barcodes, List.of(), p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    public ProductDto toDetailedDto(Product p) {
        List<LocationStockDto> stocks = inventoryRepository.findByProductId(p.getId()).stream()
                .map(i -> new LocationStockDto(
                        i.getLocation().getId(),
                        i.getLocation().getLocationName(),
                        i.getLocation().getLocationCode(),
                        i.getLocation().getLocationType().name(),
                        i.getQuantity()))
                .toList();
        long total = stocks.stream().mapToLong(LocationStockDto::quantity).sum();
        List<BarcodeDto> barcodes = barcodeRepository.findByProductId(p.getId()).stream().map(this::toBarcodeDto).toList();
        return new ProductDto(
                p.getId(), p.getProductName(), p.getSku(),
                p.getCategory().getId(), p.getCategory().getCategoryName(),
                p.getBrand() != null ? p.getBrand().getId() : null,
                p.getBrand() != null ? p.getBrand().getBrandName() : null,
                p.getModel(), p.getDescription(),
                p.getPurchasePrice(), p.getSellingPrice(),
                p.getMinimumStockLevel(), p.getTrackingType(), p.getActive(),
                total, barcodes, stocks, p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
