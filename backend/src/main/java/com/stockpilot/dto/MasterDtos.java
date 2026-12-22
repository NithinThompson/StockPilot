package com.stockpilot.dto;

import com.stockpilot.entity.LocationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public class MasterDtos {

    // Users
    public record CreateUserRequest(
            @NotBlank String fullName,
            @NotBlank @Size(min = 3, max = 50) String username,
            @Email String email,
            @NotBlank @Size(min = 6) String password,
            @NotBlank String role
    ) {}

    public record UpdateUserRequest(
            @NotBlank String fullName,
            @Email String email,
            String password,
            String role,
            Boolean active
    ) {}

    public record UserDto(
            Long id,
            String fullName,
            String username,
            String email,
            Boolean active,
            List<String> roles,
            LocalDateTime createdAt
    ) {}

    // Categories
    public record CategoryRequest(
            @NotBlank String categoryName,
            String description,
            Boolean active
    ) {}

    public record CategoryDto(
            Long id,
            String categoryName,
            String description,
            Boolean active,
            LocalDateTime createdAt
    ) {}

    // Brands
    public record BrandRequest(
            @NotBlank String brandName,
            String description,
            Boolean active
    ) {}

    public record BrandDto(
            Long id,
            String brandName,
            String description,
            Boolean active,
            LocalDateTime createdAt
    ) {}

    // Suppliers
    public record SupplierRequest(
            @NotBlank String supplierName,
            String contactNumber,
            @Email String email,
            String address,
            Boolean active
    ) {}

    public record SupplierDto(
            Long id,
            String supplierName,
            String contactNumber,
            String email,
            String address,
            Boolean active,
            LocalDateTime createdAt
    ) {}

    // Locations
    public record LocationRequest(
            @NotBlank String locationName,
            @NotBlank String locationCode,
            @NotNull LocationType locationType,
            String address,
            Boolean active
    ) {}

    public record LocationDto(
            Long id,
            String locationName,
            String locationCode,
            LocationType locationType,
            String address,
            Boolean active,
            long totalUnits,
            LocalDateTime createdAt
    ) {}
}
