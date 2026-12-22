import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [quickSearch, setQuickSearch] = useState('');

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const handleQuickSearch = (e) => {
    e.preventDefault();
    if (quickSearch.trim()) {
      navigate(`/products?q=${encodeURIComponent(quickSearch.trim())}`);
      setQuickSearch('');
    }
  };

  const initials = (user?.fullName || user?.username || 'U')
    .split(' ')
    .map((p) => p[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  const closeMobile = () => setSidebarOpen(false);

  return (
    <div className="sp-shell">
      {sidebarOpen && <div className="sp-backdrop d-lg-none" onClick={closeMobile} />}

      <aside className={`sp-sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div>
          <div className="sp-sidebar-brand justify-content-between">
            <div className="d-flex align-items-center gap-2">
              <div className="sp-brand-mark">
                <i className="bi bi-box-seam-fill" aria-hidden="true" />
              </div>
              <div>
                <div className="sp-headline fw-bold" style={{ fontSize: '15px', lineHeight: 1.1 }}>
                  STOCKPILOT
                </div>
                <div className="text-muted" style={{ fontSize: '11px' }}>
                  Inventory Ops
                </div>
              </div>
            </div>
            <button
              type="button"
              className="btn btn-sm btn-light d-lg-none"
              onClick={closeMobile}
              aria-label="Close navigation"
            >
              <i className="bi bi-x-lg" />
            </button>
          </div>

          <nav aria-label="Primary navigation" className="mt-2">
            <div className="sp-nav-group">
              <span className="sp-nav-label">Overview</span>
              <NavLink to="/" end className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-grid-1x2" /> Dashboard
              </NavLink>
            </div>

            <div className="sp-nav-group">
              <span className="sp-nav-label">Catalog & Network</span>
              <NavLink to="/products" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-cpu" /> Products
              </NavLink>
              <NavLink to="/categories" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-tags" /> Categories
              </NavLink>
              <NavLink to="/brands" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-bookmark-star" /> Brands
              </NavLink>
              <NavLink to="/suppliers" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-truck" /> Suppliers
              </NavLink>
              <NavLink to="/locations" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-shop" /> Locations
              </NavLink>
            </div>

            <div className="sp-nav-group">
              <span className="sp-nav-label">Stock Operations</span>
              <NavLink to="/inventory" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-boxes" /> Inventory
              </NavLink>
              <NavLink to="/purchases" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-cart-plus" /> Purchases
              </NavLink>
              <NavLink to="/stock-out" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-box-arrow-up-right" /> Stock-Out
              </NavLink>
              <NavLink to="/transfers" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-arrow-left-right" /> Stock Transfers
              </NavLink>
              <NavLink to="/adjustments" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-sliders" /> Adjustments
              </NavLink>
            </div>

            <div className="sp-nav-group">
              <span className="sp-nav-label">Tools & Admin</span>
              <NavLink to="/barcode-scanner" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-upc-scan" /> Barcode Scanner
              </NavLink>
              <NavLink to="/reports" className="sp-nav-link" onClick={closeMobile}>
                <i className="bi bi-bar-chart-line" /> Reports
              </NavLink>
              {isAdmin && (
                <NavLink to="/users" className="sp-nav-link" onClick={closeMobile}>
                  <i className="bi bi-people" /> User Management
                </NavLink>
              )}
            </div>
          </nav>
        </div>

        <div className="p-3 border-top" style={{ borderColor: 'var(--sp-outline-subtle)' }}>
          <div
            className="d-flex align-items-center gap-2 px-2 py-2 rounded"
            style={{ backgroundColor: 'var(--sp-surface-low)' }}
          >
            <span
              className="rounded-circle bg-success flex-shrink-0"
              style={{ width: 8, height: 8 }}
              aria-hidden="true"
            />
            <div className="small lh-sm">
              <div className="fw-semibold" style={{ fontSize: 12 }}>Spring Boot API</div>
              <div className="text-muted" style={{ fontSize: 11 }}>MySQL 8 · Connected</div>
            </div>
          </div>
        </div>
      </aside>

      <div className="sp-main">
        <header className="sp-header">
          <div className="d-flex align-items-center gap-3 flex-grow-1" style={{ maxWidth: 480 }}>
            <button
              type="button"
              className="btn btn-sm btn-sp-secondary d-lg-none"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open navigation"
            >
              <i className="bi bi-list fs-5" />
            </button>
            <form onSubmit={handleQuickSearch} className="position-relative w-100">
              <i
                className="bi bi-search position-absolute text-muted"
                style={{ left: 12, top: '50%', transform: 'translateY(-50%)', pointerEvents: 'none' }}
              />
              <input
                type="search"
                className="form-control form-control-sm"
                placeholder="Search products, SKUs, or barcodes..."
                value={quickSearch}
                onChange={(e) => setQuickSearch(e.target.value)}
                style={{
                  paddingLeft: 34,
                  backgroundColor: 'var(--sp-surface-low)',
                  borderColor: 'var(--sp-outline-subtle)',
                  borderRadius: '8px',
                  height: 36,
                }}
              />
            </form>
          </div>

          <div className="d-flex align-items-center gap-3">
            <button
              type="button"
              className="btn btn-sm btn-sp-primary d-inline-flex align-items-center gap-2"
              onClick={() => navigate('/barcode-scanner')}
            >
              <i className="bi bi-upc-scan" />
              <span className="d-none sm-inline d-sm-inline">Scan barcode</span>
            </button>

            <div className="d-flex align-items-center gap-2 ps-3 border-start" style={{ borderColor: 'var(--sp-outline-subtle)' }}>
              <div
                className="rounded-circle d-flex align-items-center justify-content-center fw-semibold flex-shrink-0"
                style={{
                  width: 34,
                  height: 34,
                  backgroundColor: 'var(--sp-secondary-container)',
                  color: 'var(--sp-on-secondary-container)',
                  fontSize: 12,
                }}
              >
                {initials}
              </div>
              <div className="d-none d-md-block lh-sm">
                <div className="fw-semibold" style={{ fontSize: 13 }}>{user?.fullName || user?.username}</div>
                <div className="text-muted" style={{ fontSize: 11 }}>{isAdmin ? 'Admin' : 'Staff'}</div>
              </div>
              <button
                type="button"
                className="btn btn-sm btn-link text-muted p-1 ms-1"
                onClick={handleLogout}
                title="Sign out"
                aria-label="Sign out"
              >
                <i className="bi bi-box-arrow-right fs-5" />
              </button>
            </div>
          </div>
        </header>

        <main className="sp-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
