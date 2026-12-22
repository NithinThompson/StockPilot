-- =============================================================================
-- STOCKPILOT Seed Master Data V2
-- Roles + sample electronics/appliances categories, brands, locations, suppliers
-- =============================================================================

INSERT INTO roles (role_name) VALUES ('ADMIN'), ('STAFF');

INSERT INTO categories (category_name, description, active, created_at) VALUES
('Televisions', 'Smart LED, OLED, and QLED televisions', TRUE, UTC_TIMESTAMP()),
('Laptops', 'Business, ultrabook, and consumer laptops', TRUE, UTC_TIMESTAMP()),
('Refrigerators', 'Single-door, double-door, and side-by-side refrigerators', TRUE, UTC_TIMESTAMP()),
('Washing Machines', 'Front-load and top-load washing machines', TRUE, UTC_TIMESTAMP()),
('Air Conditioners', 'Split and window air conditioners', TRUE, UTC_TIMESTAMP()),
('Mobile Phones', 'Smartphones and feature phones', TRUE, UTC_TIMESTAMP()),
('Computer Accessories', 'Cables, chargers, mice, keyboards, and hubs', TRUE, UTC_TIMESTAMP()),
('Audio Devices', 'Speakers, soundbars, and headphones', TRUE, UTC_TIMESTAMP());

INSERT INTO brands (brand_name, description, active, created_at) VALUES
('Samsung', 'Consumer electronics and home appliances', TRUE, UTC_TIMESTAMP()),
('LG', 'Home appliances and display technology', TRUE, UTC_TIMESTAMP()),
('Sony', 'Audio, video, and television systems', TRUE, UTC_TIMESTAMP()),
('HP', 'Laptops, desktops, and accessories', TRUE, UTC_TIMESTAMP()),
('Dell', 'Computing hardware and peripherals', TRUE, UTC_TIMESTAMP()),
('Lenovo', 'Laptops and computer accessories', TRUE, UTC_TIMESTAMP()),
('Bosch', 'Premium home appliances', TRUE, UTC_TIMESTAMP()),
('Anker', 'Charging cables, adapters, and audio gear', TRUE, UTC_TIMESTAMP());

INSERT INTO locations (location_name, location_code, location_type, address, active, created_at) VALUES
('Main Warehouse', 'WH-MAIN', 'WAREHOUSE', 'Plot 42, Industrial Park, Sector 7', TRUE, UTC_TIMESTAMP()),
('Retail Shop A', 'RT-A01', 'RETAIL', '18 MG Road, Central Arcade', TRUE, UTC_TIMESTAMP()),
('Wholesale Outlet', 'WS-01', 'WHOLESALE', '214 Trade Hub Boulevard', TRUE, UTC_TIMESTAMP());

INSERT INTO suppliers (supplier_name, contact_number, email, address, active, created_at) VALUES
('Apex Electronics Distribution', '+91-9876543210', 'orders@apexelectronics.example', 'Tower B, Logistics Park', TRUE, UTC_TIMESTAMP()),
('Global Appliance Supply Co.', '+91-9123456780', 'dispatch@globalappliance.example', '45 Harbor Freight Road', TRUE, UTC_TIMESTAMP()),
('Prime Tech Accessories', '+91-9988776655', 'supply@primetech.example', '88 Tech Corridor Avenue', TRUE, UTC_TIMESTAMP());
