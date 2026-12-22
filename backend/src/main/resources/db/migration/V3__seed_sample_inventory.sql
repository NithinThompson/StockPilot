-- =============================================================================
-- STOCKPILOT Realistic Electronics & Home Appliances Sample Inventory V3
-- Populates products, barcodes, serialized units, location balances,
-- purchases (CONFIRMED + 1 DRAFT), stock-outs, transfers, adjustments,
-- and complete immutable stock_movements ledger.
-- =============================================================================

-- 1. PRODUCTS (9 Serialized + 5 Quantity-based = 14 SKUs)
INSERT INTO products (product_name, sku, category_id, brand_id, model, description, purchase_price, selling_price, minimum_stock_level, tracking_type, active, created_at, updated_at)
VALUES
('Samsung 55" Crystal 4K Smart LED TV', 'TV-SAM-55CU77',
    (SELECT id FROM categories WHERE category_name = 'Televisions'),
    (SELECT id FROM brands WHERE brand_name = 'Samsung'),
    'UA55CU7700KLXL', '55-inch 4K UHD Crystal Processor Smart LED TV with HDR10+ and voice remote',
    36500.00, 45990.00, 4, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 30 DAY, UTC_TIMESTAMP()),

('LG 43" 4K UHD WebOS Smart TV', 'TV-LG-43UR75',
    (SELECT id FROM categories WHERE category_name = 'Televisions'),
    (SELECT id FROM brands WHERE brand_name = 'LG'),
    '43UR7500PSC', '43-inch 4K UHD α5 AI Processor WebOS Smart LED TV',
    25500.00, 31990.00, 3, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 28 DAY, UTC_TIMESTAMP()),

('Sony Bravia 65" 4K HDR Google TV', 'TV-SNY-65X74',
    (SELECT id FROM categories WHERE category_name = 'Televisions'),
    (SELECT id FROM brands WHERE brand_name = 'Sony'),
    'KD-65X74L', '65-inch 4K Ultra HD Google TV with X1 Processor and Dolby Audio',
    62000.00, 74990.00, 2, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 25 DAY, UTC_TIMESTAMP()),

('HP Pavilion 15 Core i5 Laptop', 'LP-HP-PAV15I5',
    (SELECT id FROM categories WHERE category_name = 'Laptops'),
    (SELECT id FROM brands WHERE brand_name = 'HP'),
    '15-eg3027TU', '13th Gen Intel Core i5, 16GB RAM, 512GB NVMe SSD, 15.6" FHD IPS',
    46000.00, 54990.00, 3, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 24 DAY, UTC_TIMESTAMP()),

('Dell Inspiron 14 Ryzen 7 Laptop', 'LP-DEL-IN14R7',
    (SELECT id FROM categories WHERE category_name = 'Laptops'),
    (SELECT id FROM brands WHERE brand_name = 'Dell'),
    'IN14-5435', 'AMD Ryzen 7, 16GB LPDDR5, 512GB SSD, 14" FHD+ Display',
    52000.00, 62490.00, 2, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 22 DAY, UTC_TIMESTAMP()),

('Lenovo ThinkPad E14 Gen 5', 'LP-LEN-E14G5',
    (SELECT id FROM categories WHERE category_name = 'Laptops'),
    (SELECT id FROM brands WHERE brand_name = 'Lenovo'),
    '21JKS0L000', 'Business ultrabook with Core i5, 16GB RAM, 512GB SSD, fingerprint reader',
    58000.00, 68990.00, 3, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP()),

('LG 260L Double Door Refrigerator', 'RF-LG-260GL',
    (SELECT id FROM categories WHERE category_name = 'Refrigerators'),
    (SELECT id FROM brands WHERE brand_name = 'LG'),
    'GL-S292RDSX', '260L Frost-Free Smart Inverter Convertible Double Door Refrigerator',
    21500.00, 26490.00, 3, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 18 DAY, UTC_TIMESTAMP()),

('Bosch 7kg Front Load Washing Machine', 'WM-BSH-7FL',
    (SELECT id FROM categories WHERE category_name = 'Washing Machines'),
    (SELECT id FROM brands WHERE brand_name = 'Bosch'),
    'WAJ2416SIN', '7kg 1200 RPM Fully-Automatic Front Load Inverter Washing Machine',
    28500.00, 34990.00, 2, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP()),

('Samsung 1.5 Ton 5-Star Inverter Split AC', 'AC-SAM-15INV',
    (SELECT id FROM categories WHERE category_name = 'Air Conditioners'),
    (SELECT id FROM brands WHERE brand_name = 'Samsung'),
    'AR18CYLZABE', '1.5 Ton 5-Star Convertible 5-in-1 Digital Inverter Split AC',
    32000.00, 39990.00, 3, 'SERIALIZED', TRUE, UTC_TIMESTAMP() - INTERVAL 15 DAY, UTC_TIMESTAMP()),

('Anker PowerLine III USB-C Cable (2m)', 'ACC-ANK-USBC2M',
    (SELECT id FROM categories WHERE category_name = 'Computer Accessories'),
    (SELECT id FROM brands WHERE brand_name = 'Anker'),
    'A8853H11', 'Heavy-duty braided 100W fast charging USB-C to USB-C cable (2 meter)',
    450.00, 899.00, 25, 'QUANTITY', TRUE, UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),

('Anker 65W GaN Fast Wall Charger', 'ACC-ANK-65GAN',
    (SELECT id FROM categories WHERE category_name = 'Computer Accessories'),
    (SELECT id FROM brands WHERE brand_name = 'Anker'),
    'A2667K11', 'Compact 3-port GaN II PPS fast charger (2×USB-C, 1×USB-A)',
    1650.00, 2799.00, 15, 'QUANTITY', TRUE, UTC_TIMESTAMP() - INTERVAL 13 DAY, UTC_TIMESTAMP()),

('HP Wireless Optical Mouse X200', 'ACC-HP-MSX200',
    (SELECT id FROM categories WHERE category_name = 'Computer Accessories'),
    (SELECT id FROM brands WHERE brand_name = 'HP'),
    '6VY95AA', '2.4GHz wireless ergonomic optical mouse with 1600 DPI tracking',
    420.00, 799.00, 20, 'QUANTITY', TRUE, UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP()),

('Lenovo Wired USB Keyboard K100', 'ACC-LEN-KB100',
    (SELECT id FROM categories WHERE category_name = 'Computer Accessories'),
    (SELECT id FROM brands WHERE brand_name = 'Lenovo'),
    'GX30L66303', 'Full-size spill-resistant wired USB keyboard for office & retail use',
    550.00, 999.00, 15, 'QUANTITY', TRUE, UTC_TIMESTAMP() - INTERVAL 11 DAY, UTC_TIMESTAMP()),

('Sony WH-CH520 Bluetooth Headphones', 'AUD-SNY-CH520',
    (SELECT id FROM categories WHERE category_name = 'Audio Devices'),
    (SELECT id FROM brands WHERE brand_name = 'Sony'),
    'WH-CH520/B', 'Wireless on-ear headphones with 50-hour battery life and multipoint pairing',
    2950.00, 4490.00, 10, 'QUANTITY', TRUE, UTC_TIMESTAMP() - INTERVAL 10 DAY, UTC_TIMESTAMP());

-- 2. PRODUCT BARCODES (EAN-13)
INSERT INTO product_barcodes (product_id, barcode_value, barcode_type, created_at) VALUES
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), '8901425001012', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'),  '8901425001029', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'),  '8901425001036', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), '8901425002019', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), '8901425002026', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'),  '8901425002033', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'),   '8901425003016', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'),    '8901425004013', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'),  '8901425005010', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'),'8901425006017', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), '8901425006024', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-HP-MSX200'), '8901425006031', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-LEN-KB100'), '8901425006048', 'EAN_13', UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'), '8901425007014', 'EAN_13', UTC_TIMESTAMP());

-- 3. INDIVIDUAL SERIALIZED UNITS (AVAILABLE, SOLD, DEFECTIVE)
INSERT INTO product_serials (product_id, serial_number, location_id, status, created_at, updated_at) VALUES
-- Samsung 55" TV (4 WH, 2 RT, 2 WS, 1 SOLD)
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-004', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-005', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 10 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-006', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 10 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-007', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 9 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-008', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 9 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 'STV55-009', NULL,                                                       'SOLD',      UTC_TIMESTAMP() - INTERVAL 20 DAY, UTC_TIMESTAMP() - INTERVAL 3 DAY),

-- LG 43" TV (3 WH, 1 RT)
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'), 'LGTV43-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 19 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'), 'LGTV43-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 19 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'), 'LGTV43-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 19 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'), 'LGTV43-004', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 8 DAY, UTC_TIMESTAMP()),

-- Sony 65" Bravia (2 WH, 1 RT)
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'), 'SNY65-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 18 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'), 'SNY65-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 18 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'), 'SNY65-003', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 7 DAY, UTC_TIMESTAMP()),

-- HP Pavilion 15 (3 WH, 2 RT, 2 WS, 1 SOLD)
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 17 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 17 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 17 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-004', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 6 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-005', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 6 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-006', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 5 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-007', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 5 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 'HPPAV-008', NULL,                                                       'SOLD',      UTC_TIMESTAMP() - INTERVAL 17 DAY, UTC_TIMESTAMP() - INTERVAL 2 DAY),

-- Dell Inspiron 14 (2 WH, 2 WS, 1 DEFECTIVE)
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), 'DEL14-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), 'DEL14-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), 'DEL14-003', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), 'DEL14-004', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), 'DEL14-005', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'DEFECTIVE', UTC_TIMESTAMP() - INTERVAL 16 DAY, UTC_TIMESTAMP() - INTERVAL 4 DAY),

-- Lenovo ThinkPad E14 (3 WH, 1 RT)
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'), 'LEN14-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 15 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'), 'LEN14-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 15 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'), 'LEN14-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 15 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'), 'LEN14-004', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 15 DAY, UTC_TIMESTAMP()),

-- LG 260L Refrigerator (3 WH, 2 RT)
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'), 'LGRF-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'), 'LGRF-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'), 'LGRF-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'), 'LGRF-004', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'), 'LGRF-005', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 14 DAY, UTC_TIMESTAMP()),

-- Bosch 7kg Washing Machine (2 WH, 1 RT)
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'), 'BSWM-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 13 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'), 'BSWM-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 13 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'), 'BSWM-003', (SELECT id FROM locations WHERE location_code = 'RT-A01'),  'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 13 DAY, UTC_TIMESTAMP()),

-- Samsung 1.5 Ton Split AC (3 WH, 2 WS)
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'), 'SMAC-001', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'), 'SMAC-002', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'), 'SMAC-003', (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'), 'SMAC-004', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'), 'SMAC-005', (SELECT id FROM locations WHERE location_code = 'WS-01'),   'AVAILABLE', UTC_TIMESTAMP() - INTERVAL 12 DAY, UTC_TIMESTAMP());

-- 4. LOCATION-WISE INVENTORY BALANCES
-- (Serialized quantities EXACTLY match COUNT(AVAILABLE) in product_serials!)
INSERT INTO inventory (product_id, location_id, quantity, updated_at) VALUES
-- Serialized products
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 4, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),  2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'),  (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 3, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-LG-43UR75'),  (SELECT id FROM locations WHERE location_code = 'RT-A01'),  1, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'),  (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'TV-SNY-65X74'),  (SELECT id FROM locations WHERE location_code = 'RT-A01'),  1, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 3, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),  2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'),  (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 3, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'LP-LEN-E14G5'),  (SELECT id FROM locations WHERE location_code = 'RT-A01'),  1, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'),   (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 3, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'RF-LG-260GL'),   (SELECT id FROM locations WHERE location_code = 'RT-A01'),  2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'),    (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 2, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'WM-BSH-7FL'),    (SELECT id FROM locations WHERE location_code = 'RT-A01'),  1, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'),  (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 3, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AC-SAM-15INV'),  (SELECT id FROM locations WHERE location_code = 'WS-01'),   2, UTC_TIMESTAMP()),

-- Quantity-based products (includes realistic low-stock balances in Retail Shop A!)
((SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'),(SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 80, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'),(SELECT id FROM locations WHERE location_code = 'RT-A01'),  22, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'),(SELECT id FROM locations WHERE location_code = 'WS-01'),   45, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 40, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),  18, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   25, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-HP-MSX200'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 60, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-HP-MSX200'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),  12, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-HP-MSX200'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   30, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-LEN-KB100'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 35, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-LEN-KB100'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),  16, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'ACC-LEN-KB100'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   20, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'), (SELECT id FROM locations WHERE location_code = 'WH-MAIN'), 25, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'), (SELECT id FROM locations WHERE location_code = 'RT-A01'),   8, UTC_TIMESTAMP()),
((SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'), (SELECT id FROM locations WHERE location_code = 'WS-01'),   14, UTC_TIMESTAMP());

-- 5. SAMPLE TRANSACTIONS & MOVEMENT LEDGER (populated if at least one user exists)
INSERT INTO purchases (purchase_number, supplier_id, location_id, purchase_date, status, total_amount, created_by, created_at)
SELECT 'PO-20261201-101',
       (SELECT id FROM suppliers WHERE supplier_name = 'Apex Electronics Distribution' LIMIT 1),
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       UTC_TIMESTAMP() - INTERVAL 20 DAY, 'CONFIRMED', 696500.00, u.id, UTC_TIMESTAMP() - INTERVAL 20 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 9, 36500.00, 328500.00
FROM purchases p WHERE p.purchase_number = 'PO-20261201-101';

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 8, 46000.00, 368000.00
FROM purchases p WHERE p.purchase_number = 'PO-20261201-101';

INSERT INTO purchases (purchase_number, supplier_id, location_id, purchase_date, status, total_amount, created_by, created_at)
SELECT 'PO-20261215-204',
       (SELECT id FROM suppliers WHERE supplier_name = 'Prime Tech Accessories' LIMIT 1),
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       UTC_TIMESTAMP() - INTERVAL 6 DAY, 'CONFIRMED', 196550.00, u.id, UTC_TIMESTAMP() - INTERVAL 6 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'), 100, 450.00, 45000.00
FROM purchases p WHERE p.purchase_number = 'PO-20261215-204';

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), 40, 1650.00, 66000.00
FROM purchases p WHERE p.purchase_number = 'PO-20261215-204';

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'), 29, 2950.00, 85550.00
FROM purchases p WHERE p.purchase_number = 'PO-20261215-204';

-- One DRAFT purchase so users can test confirming a draft right away
INSERT INTO purchases (purchase_number, supplier_id, location_id, purchase_date, status, total_amount, created_by, created_at)
SELECT 'PO-20261221-309',
       (SELECT id FROM suppliers WHERE supplier_name = 'Global Appliance Supply Co.' LIMIT 1),
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       UTC_TIMESTAMP() - INTERVAL 1 DAY, 'DRAFT', 66000.00, u.id, UTC_TIMESTAMP() - INTERVAL 1 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, subtotal)
SELECT p.id, (SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'), 40, 1650.00, 66000.00
FROM purchases p WHERE p.purchase_number = 'PO-20261221-309';

-- Stock-Out History (Confirmed)
INSERT INTO stock_outs (stock_out_number, location_id, stock_out_date, reason, status, created_by, created_at)
SELECT 'SO-20261218-401',
       (SELECT id FROM locations WHERE location_code = 'RT-A01'),
       UTC_TIMESTAMP() - INTERVAL 3 DAY, 'Walk-in customer dispatch', 'CONFIRMED', u.id, UTC_TIMESTAMP() - INTERVAL 3 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_out_items (stock_out_id, product_id, quantity)
SELECT s.id, (SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 1
FROM stock_outs s WHERE s.stock_out_number = 'SO-20261218-401';

INSERT INTO stock_outs (stock_out_number, location_id, stock_out_date, reason, status, created_by, created_at)
SELECT 'SO-20261219-402',
       (SELECT id FROM locations WHERE location_code = 'WS-01'),
       UTC_TIMESTAMP() - INTERVAL 2 DAY, 'Corporate order dispatch', 'CONFIRMED', u.id, UTC_TIMESTAMP() - INTERVAL 2 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_out_items (stock_out_id, product_id, quantity)
SELECT s.id, (SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 1
FROM stock_outs s WHERE s.stock_out_number = 'SO-20261219-402';

-- Stock Transfers (Confirmed)
INSERT INTO stock_transfers (transfer_number, source_location_id, destination_location_id, transfer_date, status, notes, created_by, created_at)
SELECT 'TR-20261211-501',
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       (SELECT id FROM locations WHERE location_code = 'RT-A01'),
       UTC_TIMESTAMP() - INTERVAL 10 DAY, 'CONFIRMED', 'Retail showroom replenishment', u.id, UTC_TIMESTAMP() - INTERVAL 10 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_transfer_items (transfer_id, product_id, quantity)
SELECT t.id, (SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'), 2
FROM stock_transfers t WHERE t.transfer_number = 'TR-20261211-501';

INSERT INTO stock_transfers (transfer_number, source_location_id, destination_location_id, transfer_date, status, notes, created_by, created_at)
SELECT 'TR-20261215-502',
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       (SELECT id FROM locations WHERE location_code = 'WS-01'),
       UTC_TIMESTAMP() - INTERVAL 5 DAY, 'CONFIRMED', 'Wholesale allocation', u.id, UTC_TIMESTAMP() - INTERVAL 5 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_transfer_items (transfer_id, product_id, quantity)
SELECT t.id, (SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'), 2
FROM stock_transfers t WHERE t.transfer_number = 'TR-20261215-502';

-- Stock Adjustment (1 defective laptop)
INSERT INTO stock_adjustments (adjustment_number, location_id, adjustment_date, reason, status, created_by, created_at)
SELECT 'ADJ-20261217-601',
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       UTC_TIMESTAMP() - INTERVAL 4 DAY, 'Display bezel damaged during warehouse unloading', 'CONFIRMED', u.id, UTC_TIMESTAMP() - INTERVAL 4 DAY
FROM users u ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_adjustment_items (adjustment_id, product_id, quantity_change)
SELECT a.id, (SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'), -1
FROM stock_adjustments a WHERE a.adjustment_number = 'ADJ-20261217-601';

-- Stock Movements Ledger (representative audit history)
INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'),
       (SELECT id FROM product_serials WHERE serial_number = 'STV55-005'),
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       (SELECT id FROM locations WHERE location_code = 'RT-A01'),
       'TRANSFER_IN', 'STOCK_TRANSFER', t.id, 1, u.id, UTC_TIMESTAMP() - INTERVAL 10 DAY, 'Transferred to Retail Shop A'
FROM stock_transfers t, users u WHERE t.transfer_number = 'TR-20261211-501' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'TV-SAM-55CU77'),
       (SELECT id FROM product_serials WHERE serial_number = 'STV55-009'),
       (SELECT id FROM locations WHERE location_code = 'RT-A01'),
       NULL,
       'STOCK_OUT', 'STOCK_OUT', s.id, -1, u.id, UTC_TIMESTAMP() - INTERVAL 3 DAY, 'Walk-in customer dispatch'
FROM stock_outs s, users u WHERE s.stock_out_number = 'SO-20261218-401' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'LP-HP-PAV15I5'),
       (SELECT id FROM product_serials WHERE serial_number = 'HPPAV-008'),
       (SELECT id FROM locations WHERE location_code = 'WS-01'),
       NULL,
       'STOCK_OUT', 'STOCK_OUT', s.id, -1, u.id, UTC_TIMESTAMP() - INTERVAL 2 DAY, 'Corporate order dispatch'
FROM stock_outs s, users u WHERE s.stock_out_number = 'SO-20261219-402' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'LP-DEL-IN14R7'),
       (SELECT id FROM product_serials WHERE serial_number = 'DEL14-005'),
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       NULL,
       'ADJUSTMENT_OUT', 'STOCK_ADJUSTMENT', a.id, -1, u.id, UTC_TIMESTAMP() - INTERVAL 4 DAY, 'Display bezel damaged during unloading'
FROM stock_adjustments a, users u WHERE a.adjustment_number = 'ADJ-20261217-601' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'ACC-ANK-USBC2M'),
       NULL, NULL,
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       'PURCHASE', 'PURCHASE', p.id, 100, u.id, UTC_TIMESTAMP() - INTERVAL 6 DAY, 'Purchase PO-20261215-204'
FROM purchases p, users u WHERE p.purchase_number = 'PO-20261215-204' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'ACC-ANK-65GAN'),
       NULL, NULL,
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       'PURCHASE', 'PURCHASE', p.id, 40, u.id, UTC_TIMESTAMP() - INTERVAL 6 DAY, 'Purchase PO-20261215-204'
FROM purchases p, users u WHERE p.purchase_number = 'PO-20261215-204' ORDER BY u.id ASC LIMIT 1;

INSERT INTO stock_movements (product_id, serial_id, source_location_id, destination_location_id, movement_type, reference_type, reference_id, quantity_change, created_by, movement_date, notes)
SELECT (SELECT id FROM products WHERE sku = 'AUD-SNY-CH520'),
       NULL, NULL,
       (SELECT id FROM locations WHERE location_code = 'WH-MAIN'),
       'PURCHASE', 'PURCHASE', p.id, 29, u.id, UTC_TIMESTAMP() - INTERVAL 6 DAY, 'Purchase PO-20261215-204'
FROM purchases p, users u WHERE p.purchase_number = 'PO-20261215-204' ORDER BY u.id ASC LIMIT 1;
