package com.stockpilot.service;

import com.stockpilot.dto.MasterDtos.*;
import com.stockpilot.entity.*;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MasterDataService {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final SupplierRepository supplierRepository;
    private final LocationRepository locationRepository;
    private final InventoryRepository inventoryRepository;

    public MasterDataService(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            SupplierRepository supplierRepository,
            LocationRepository locationRepository,
            InventoryRepository inventoryRepository) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.supplierRepository = supplierRepository;
        this.locationRepository = locationRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // Categories
    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getCategoryName(), c.getDescription(), c.getActive(), c.getCreatedAt()))
                .toList();
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest req) {
        String name = req.categoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new ConflictException("DUPLICATE_CATEGORY", "Category already exists: " + name);
        }
        Category c = new Category();
        c.setCategoryName(name);
        c.setDescription(req.description());
        c.setActive(req.active() == null || req.active());
        c = categoryRepository.save(c);
        return new CategoryDto(c.getId(), c.getCategoryName(), c.getDescription(), c.getActive(), c.getCreatedAt());
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        String name = req.categoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("DUPLICATE_CATEGORY", "Category already exists: " + name);
        }
        c.setCategoryName(name);
        c.setDescription(req.description());
        if (req.active() != null) c.setActive(req.active());
        c = categoryRepository.save(c);
        return new CategoryDto(c.getId(), c.getCategoryName(), c.getDescription(), c.getActive(), c.getCreatedAt());
    }

    // Brands
    public List<BrandDto> listBrands() {
        return brandRepository.findAll().stream()
                .map(b -> new BrandDto(b.getId(), b.getBrandName(), b.getDescription(), b.getActive(), b.getCreatedAt()))
                .toList();
    }

    @Transactional
    public BrandDto createBrand(BrandRequest req) {
        String name = req.brandName().trim();
        if (brandRepository.existsByBrandNameIgnoreCase(name)) {
            throw new ConflictException("DUPLICATE_BRAND", "Brand already exists: " + name);
        }
        Brand b = new Brand();
        b.setBrandName(name);
        b.setDescription(req.description());
        b.setActive(req.active() == null || req.active());
        b = brandRepository.save(b);
        return new BrandDto(b.getId(), b.getBrandName(), b.getDescription(), b.getActive(), b.getCreatedAt());
    }

    @Transactional
    public BrandDto updateBrand(Long id, BrandRequest req) {
        Brand b = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        String name = req.brandName().trim();
        if (brandRepository.existsByBrandNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("DUPLICATE_BRAND", "Brand already exists: " + name);
        }
        b.setBrandName(name);
        b.setDescription(req.description());
        if (req.active() != null) b.setActive(req.active());
        b = brandRepository.save(b);
        return new BrandDto(b.getId(), b.getBrandName(), b.getDescription(), b.getActive(), b.getCreatedAt());
    }

    // Suppliers
    public List<SupplierDto> listSuppliers(String q) {
        List<Supplier> list = (q == null || q.isBlank()) ? supplierRepository.findAll() : supplierRepository.search(q.trim());
        return list.stream()
                .map(s -> new SupplierDto(s.getId(), s.getSupplierName(), s.getContactNumber(), s.getEmail(), s.getAddress(), s.getActive(), s.getCreatedAt()))
                .toList();
    }

    public SupplierDto getSupplier(Long id) {
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        return new SupplierDto(s.getId(), s.getSupplierName(), s.getContactNumber(), s.getEmail(), s.getAddress(), s.getActive(), s.getCreatedAt());
    }

    @Transactional
    public SupplierDto createSupplier(SupplierRequest req) {
        Supplier s = new Supplier();
        s.setSupplierName(req.supplierName().trim());
        s.setContactNumber(req.contactNumber());
        s.setEmail(req.email());
        s.setAddress(req.address());
        s.setActive(req.active() == null || req.active());
        s = supplierRepository.save(s);
        return new SupplierDto(s.getId(), s.getSupplierName(), s.getContactNumber(), s.getEmail(), s.getAddress(), s.getActive(), s.getCreatedAt());
    }

    @Transactional
    public SupplierDto updateSupplier(Long id, SupplierRequest req) {
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        s.setSupplierName(req.supplierName().trim());
        s.setContactNumber(req.contactNumber());
        s.setEmail(req.email());
        s.setAddress(req.address());
        if (req.active() != null) s.setActive(req.active());
        s = supplierRepository.save(s);
        return new SupplierDto(s.getId(), s.getSupplierName(), s.getContactNumber(), s.getEmail(), s.getAddress(), s.getActive(), s.getCreatedAt());
    }

    // Locations
    public List<LocationDto> listLocations() {
        return locationRepository.findAll().stream()
                .map(l -> new LocationDto(
                        l.getId(), l.getLocationName(), l.getLocationCode(), l.getLocationType(),
                        l.getAddress(), l.getActive(), inventoryRepository.sumQuantityByLocationId(l.getId()), l.getCreatedAt()))
                .toList();
    }

    public LocationDto getLocation(Long id) {
        Location l = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        return new LocationDto(
                l.getId(), l.getLocationName(), l.getLocationCode(), l.getLocationType(),
                l.getAddress(), l.getActive(), inventoryRepository.sumQuantityByLocationId(l.getId()), l.getCreatedAt());
    }

    @Transactional
    public LocationDto createLocation(LocationRequest req) {
        String code = req.locationCode().trim().toUpperCase();
        if (locationRepository.existsByLocationCodeIgnoreCase(code)) {
            throw new ConflictException("DUPLICATE_LOCATION_CODE", "Location code already exists: " + code);
        }
        Location l = new Location();
        l.setLocationName(req.locationName().trim());
        l.setLocationCode(code);
        l.setLocationType(req.locationType());
        l.setAddress(req.address());
        l.setActive(req.active() == null || req.active());
        l = locationRepository.save(l);
        return new LocationDto(l.getId(), l.getLocationName(), l.getLocationCode(), l.getLocationType(), l.getAddress(), l.getActive(), 0, l.getCreatedAt());
    }

    @Transactional
    public LocationDto updateLocation(Long id, LocationRequest req) {
        Location l = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        String code = req.locationCode().trim().toUpperCase();
        if (locationRepository.existsByLocationCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ConflictException("DUPLICATE_LOCATION_CODE", "Location code already exists: " + code);
        }
        l.setLocationName(req.locationName().trim());
        l.setLocationCode(code);
        l.setLocationType(req.locationType());
        l.setAddress(req.address());
        if (req.active() != null) l.setActive(req.active());
        l = locationRepository.save(l);
        return new LocationDto(l.getId(), l.getLocationName(), l.getLocationCode(), l.getLocationType(), l.getAddress(), l.getActive(), inventoryRepository.sumQuantityByLocationId(l.getId()), l.getCreatedAt());
    }
}
