-- =============================================================================
-- STOCKPILOT Database Schema Migration V1
-- Engine: MySQL 8 (InnoDB)
-- Database: stockpilot_db
-- Total tables: 20 (strict dependency order per DATABASE_SCHEMA.md v1.0)
-- =============================================================================

-- PHASE 1: MASTER TABLES

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(30) NOT NULL,
    CONSTRAINT uk_roles_role_name UNIQUE (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NULL,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_categories_name UNIQUE (category_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_brands_name UNIQUE (brand_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(150) NOT NULL,
    contact_number VARCHAR(20) NULL,
    email VARCHAR(100) NULL,
    address TEXT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE locations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_name VARCHAR(150) NOT NULL,
    location_code VARCHAR(50) NOT NULL,
    location_type VARCHAR(20) NOT NULL,
    address TEXT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_locations_code UNIQUE (location_code),
    CONSTRAINT chk_locations_type CHECK (location_type IN ('RETAIL', 'WHOLESALE', 'WAREHOUSE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PHASE 2: PRODUCT TABLES

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    category_id BIGINT NOT NULL,
    brand_id BIGINT NULL,
    model VARCHAR(100) NULL,
    description TEXT NULL,
    purchase_price DECIMAL(12,2) NOT NULL,
    selling_price DECIMAL(12,2) NOT NULL,
    minimum_stock_level INT NOT NULL DEFAULT 0,
    tracking_type VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_products_sku UNIQUE (sku),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_products_brand FOREIGN KEY (brand_id) REFERENCES brands (id),
    CONSTRAINT chk_products_tracking CHECK (tracking_type IN ('QUANTITY', 'SERIALIZED')),
    CONSTRAINT chk_products_prices CHECK (purchase_price >= 0 AND selling_price >= 0),
    CONSTRAINT chk_products_min_stock CHECK (minimum_stock_level >= 0),
    INDEX idx_products_sku (sku),
    INDEX idx_products_name (product_name),
    INDEX idx_products_category (category_id),
    INDEX idx_products_brand (brand_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_barcodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    barcode_value VARCHAR(100) NOT NULL,
    barcode_type VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_product_barcodes_value UNIQUE (barcode_value),
    CONSTRAINT fk_product_barcodes_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    INDEX idx_product_barcodes_value (barcode_value),
    INDEX idx_product_barcodes_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_inventory_product_location UNIQUE (product_id, location_id),
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_inventory_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT chk_inventory_non_negative CHECK (quantity >= 0),
    INDEX idx_inventory_product (product_id),
    INDEX idx_inventory_location (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_serials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    serial_number VARCHAR(150) NOT NULL,
    location_id BIGINT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_product_serials_number UNIQUE (serial_number),
    CONSTRAINT fk_product_serials_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_product_serials_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT chk_product_serials_status CHECK (status IN ('AVAILABLE', 'SOLD', 'DEFECTIVE')),
    INDEX idx_product_serials_number (serial_number),
    INDEX idx_product_serials_product_location (product_id, location_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PHASE 3: TRANSACTION TABLES

CREATE TABLE purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_number VARCHAR(50) NOT NULL,
    supplier_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    purchase_date DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_purchases_number UNIQUE (purchase_number),
    CONSTRAINT fk_purchases_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id),
    CONSTRAINT fk_purchases_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT fk_purchases_user FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_purchases_status CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),
    INDEX idx_purchases_date (purchase_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE purchase_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_purchase_items_purchase FOREIGN KEY (purchase_id) REFERENCES purchases (id) ON DELETE CASCADE,
    CONSTRAINT fk_purchase_items_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_purchase_items_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_outs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_out_number VARCHAR(50) NOT NULL,
    location_id BIGINT NOT NULL,
    stock_out_date DATETIME NOT NULL,
    reason VARCHAR(100) NULL,
    status VARCHAR(20) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_stock_outs_number UNIQUE (stock_out_number),
    CONSTRAINT fk_stock_outs_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_outs_user FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_stock_outs_status CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),
    INDEX idx_stock_outs_date (stock_out_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_out_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_out_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_stock_out_items_stock_out FOREIGN KEY (stock_out_id) REFERENCES stock_outs (id) ON DELETE CASCADE,
    CONSTRAINT fk_stock_out_items_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_stock_out_items_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_number VARCHAR(50) NOT NULL,
    source_location_id BIGINT NOT NULL,
    destination_location_id BIGINT NOT NULL,
    transfer_date DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_stock_transfers_number UNIQUE (transfer_number),
    CONSTRAINT fk_stock_transfers_source FOREIGN KEY (source_location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_transfers_dest FOREIGN KEY (destination_location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_transfers_user FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_stock_transfers_status CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),
    CONSTRAINT chk_stock_transfers_diff_loc CHECK (source_location_id <> destination_location_id),
    INDEX idx_stock_transfers_date (transfer_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_transfer_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_stock_transfer_items_transfer FOREIGN KEY (transfer_id) REFERENCES stock_transfers (id) ON DELETE CASCADE,
    CONSTRAINT fk_stock_transfer_items_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_stock_transfer_items_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_adjustments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_number VARCHAR(50) NOT NULL,
    location_id BIGINT NOT NULL,
    adjustment_date DATETIME NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_stock_adjustments_number UNIQUE (adjustment_number),
    CONSTRAINT fk_stock_adjustments_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_adjustments_user FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_stock_adjustments_status CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),
    INDEX idx_stock_adjustments_date (adjustment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_adjustment_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity_change INT NOT NULL,
    CONSTRAINT fk_stock_adjustment_items_adj FOREIGN KEY (adjustment_id) REFERENCES stock_adjustments (id) ON DELETE CASCADE,
    CONSTRAINT fk_stock_adjustment_items_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT chk_stock_adjustment_items_nonzero CHECK (quantity_change <> 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PHASE 4: TRACKING / IMMUTABLE AUDIT LEDGER

CREATE TABLE stock_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    serial_id BIGINT NULL,
    source_location_id BIGINT NULL,
    destination_location_id BIGINT NULL,
    movement_type VARCHAR(30) NOT NULL,
    reference_type VARCHAR(30) NOT NULL,
    reference_id BIGINT NOT NULL,
    quantity_change INT NOT NULL,
    created_by BIGINT NOT NULL,
    movement_date DATETIME NOT NULL,
    notes VARCHAR(255) NULL,
    CONSTRAINT fk_stock_movements_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_stock_movements_serial FOREIGN KEY (serial_id) REFERENCES product_serials (id),
    CONSTRAINT fk_stock_movements_source FOREIGN KEY (source_location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_movements_dest FOREIGN KEY (destination_location_id) REFERENCES locations (id),
    CONSTRAINT fk_stock_movements_user FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_stock_movements_type CHECK (movement_type IN (
        'OPENING_STOCK', 'PURCHASE', 'STOCK_OUT', 'TRANSFER_OUT', 'TRANSFER_IN', 'ADJUSTMENT_IN', 'ADJUSTMENT_OUT'
    )),
    INDEX idx_stock_movements_product (product_id),
    INDEX idx_stock_movements_date (movement_date),
    INDEX idx_stock_movements_ref (reference_type, reference_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
