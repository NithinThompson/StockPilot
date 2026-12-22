# STOCKPILOT — Electronics & Home Appliances Inventory Management System

A full-stack Java inventory management platform built for retail, wholesale, and warehouse operations with quantity-based tracking, individual serial-number tracking, barcode scanning (`@zxing/browser` + USB keyboard scanners), transactional stock workflows, and immutable movement history.

> **Scope:** STOCKPILOT is strictly an inventory management system. It intentionally excludes GST billing, customer invoices, payment gateways, accounting, CRM, IMEI, and warranty modules.

---

## Architecture

- **Frontend:** React 18, Vite, Bootstrap 5, Bootstrap Icons, React Router DOM, Axios, React Context API, `@zxing/browser`
- **Backend:** Java 21 target, Spring Boot 3.4, Spring Web, Spring Data JPA (Hibernate), Spring Security, JWT, BCrypt, Bean Validation
- **Database:** MySQL 8 (`stockpilot_db`) with Flyway migrations (20 InnoDB tables)
- **Design System:** Implemented from Stitch project `15220853499253269467` (`DESIGN.md` tokens: cool-white `#F7F9FB`, Precision Cobalt `#004AC6`, Deep Teal `#006A61`, Space Grotesk / Geist / Geist Mono)

---

## Database Schema (20 Tables via Flyway)

- **Master:** `roles`, `users`, `user_roles`, `categories`, `brands`, `suppliers`, `locations`
- **Catalog & Stock:** `products`, `product_barcodes`, `inventory`, `product_serials`
- **Transactions:** `purchases`, `purchase_items`, `stock_outs`, `stock_out_items`, `stock_transfers`, `stock_transfer_items`, `stock_adjustments`, `stock_adjustment_items`
- **Audit Ledger:** `stock_movements` (immutable)

---

## Quick Start

### 1. Database Setup (MySQL 8)
MySQL Server 8.0 should be running on `localhost:3306`. Flyway creates `stockpilot_db` tables and seeds master data automatically on backend startup.

### 2. Backend Setup (Spring Boot)
Set environment variables (see `backend/.env.example`):

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:BOOTSTRAP_ADMIN_USERNAME="admin"
$env:BOOTSTRAP_ADMIN_EMAIL="admin@stockpilot.io"
$env:BOOTSTRAP_ADMIN_PASSWORD="ChangeMe#2026"
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8080/api/v1`.

### 3. Frontend Setup (React + Vite)

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

---

## Running Tests

### Frontend (Vitest + React Testing Library)
```powershell
cd frontend
npm test
npm run build
```

### Backend (JUnit 5 + Mockito)
```powershell
cd backend
mvn test
```

---

## REST API Overview (`/api/v1`)

| Module | Key Endpoints |
| :--- | :--- |
| Auth | `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `GET /auth/me` |
| Users (Admin) | `GET /users`, `POST /users`, `PUT /users/{id}` |
| Master Data | `/categories`, `/brands`, `/suppliers`, `/locations` |
| Products | `GET /products`, `POST /products`, `PUT /products/{id}`, `PATCH /products/{id}/status`, `GET /products/{id}/barcodes`, `GET /products/{id}/serials` |
| Barcodes | `POST /barcodes`, `GET /barcodes/lookup/{value}`, `DELETE /barcodes/{id}` |
| Inventory | `GET /inventory`, `GET /inventory/low-stock`, `GET /inventory/movements`, `GET /inventory/serials/lookup/{serialNumber}`, `POST /inventory/opening-stock` |
| Transactions | `/purchases`, `/stock-outs`, `/transfers`, `/adjustments` (with `/confirm` and `/cancel`) |
| Dashboard | `GET /dashboard/summary`, `GET /dashboard/low-stock`, `GET /dashboard/recent-movements` |
| Reports | `GET /reports/{overall-stock|location-stock|product-stock|category-stock|low-stock|purchases|stock-outs|transfers|adjustments}` |
