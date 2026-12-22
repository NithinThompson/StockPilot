import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { LoadingSpinner, StatusBadge, formatDateTime, formatCurrency } from '../components/Common';
import { useToast } from '../context/ToastContext';

export default function DashboardPage() {
  const navigate = useNavigate();
  const { notify } = useToast();
  const [summary, setSummary] = useState(null);
  const [lowStock, setLowStock] = useState([]);
  const [movements, setMovements] = useState([]);
  const [selectedLocationId, setSelectedLocationId] = useState('');
  const [loading, setLoading] = useState(true);

  const loadData = async (locId = '') => {
    setLoading(true);
    try {
      const qs = locId ? `?locationId=${locId}` : '';
      const [sumRes, lowRes, movRes] = await Promise.all([
        api.get(`/dashboard/summary${qs}`),
        api.get(`/dashboard/low-stock${qs}`),
        api.get('/dashboard/recent-movements'),
      ]);
      setSummary(sumRes.data.data);
      setLowStock(lowRes.data.data || []);
      setMovements(movRes.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err, 'Failed to load dashboard data.'), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData(selectedLocationId);
  }, [selectedLocationId]);

  if (loading && !summary) return <LoadingSpinner label="Loading inventory overview..." />;

  const kpis = [
    { label: 'Active products', value: summary?.totalProducts ?? 0, icon: 'bi-cpu', tone: 'primary' },
    { label: 'Total stock units', value: summary?.totalStock ?? 0, icon: 'bi-boxes', tone: 'success' },
    { label: 'Low-stock alerts', value: summary?.lowStockCount ?? 0, icon: 'bi-exclamation-triangle', tone: 'warning' },
    { label: 'Categories', value: summary?.totalCategories ?? 0, icon: 'bi-tags', tone: 'secondary' },
    { label: 'Suppliers', value: summary?.totalSuppliers ?? 0, icon: 'bi-truck', tone: 'primary' },
    { label: 'Locations', value: summary?.totalLocations ?? 0, icon: 'bi-shop', tone: 'secondary' },
  ];

  return (
    <div>
      <div className="d-flex flex-column flex-lg-row align-items-lg-end justify-content-between gap-3 mb-4">
        <div>
          <h1 className="sp-headline fw-bold mb-1" style={{ fontSize: 28 }}>Inventory overview</h1>
          <p className="text-muted mb-0">
            Track stock quantities and individual serial numbers across retail, wholesale, and warehouse locations.
          </p>
        </div>

        <div className="d-flex flex-wrap align-items-center gap-2">
          <div className="sp-tabs" role="tablist" aria-label="Filter by business location">
            <button
              type="button"
              className={`sp-tab ${selectedLocationId === '' ? 'active' : ''}`}
              onClick={() => setSelectedLocationId('')}
            >
              All locations
            </button>
            {(summary?.locationSummary || []).map((loc) => (
              <button
                key={loc.id}
                type="button"
                className={`sp-tab ${String(selectedLocationId) === String(loc.id) ? 'active' : ''}`}
                onClick={() => setSelectedLocationId(String(loc.id))}
              >
                {loc.locationName}
              </button>
            ))}
          </div>

          <button type="button" className="btn btn-sp-secondary d-inline-flex align-items-center gap-2" onClick={() => navigate('/transfers')}>
            <i className="bi bi-arrow-left-right" /> Transfer stock
          </button>
        </div>
      </div>

      {/* KPI Grid */}
      <div className="row g-3 mb-4">
        {kpis.map((k) => (
          <div key={k.label} className="col-6 col-md-4 col-xl-2">
            <div className="sp-kpi-card">
              <div className="d-flex align-items-center justify-content-between">
                <span className="sp-kpi-label">{k.label}</span>
                <i className={`bi ${k.icon} text-${k.tone === 'warning' ? 'warning' : k.tone === 'success' ? 'success' : k.tone === 'secondary' ? 'secondary' : 'primary'}`} />
              </div>
              <div className="sp-kpi-value">{Number(k.value).toLocaleString()}</div>
            </div>
          </div>
        ))}
      </div>

      {/* Location-wise Summary + Low Stock Alerts */}
      <div className="row g-4 mb-4">
        <div className="col-lg-5">
          <div className="sp-card h-100">
            <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h5 className="sp-headline fw-bold mb-0 fs-6">Location-wise stock summary</h5>
              <Link to="/locations" className="small text-decoration-none">Manage</Link>
            </div>
            <div className="table-responsive">
              <table className="table sp-table">
                <thead>
                  <tr>
                    <th>Location</th>
                    <th>Type</th>
                    <th className="text-end">Units</th>
                  </tr>
                </thead>
                <tbody>
                  {(summary?.locationSummary || []).map((loc) => (
                    <tr key={loc.id}>
                      <td>
                        <div className="fw-medium">{loc.locationName}</div>
                        <span className="sp-tag-mono">{loc.locationCode}</span>
                      </td>
                      <td><StatusBadge status={loc.locationType} /></td>
                      <td className="text-end fw-semibold tabular-nums">{Number(loc.totalUnits).toLocaleString()}</td>
                    </tr>
                  ))}
                  {!(summary?.locationSummary || []).length && (
                    <tr><td colSpan={3} className="text-center text-muted py-4">No locations configured.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="sp-card h-100">
            <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h5 className="sp-headline fw-bold mb-0 fs-6">Low-stock alerts</h5>
              <Link to="/reports" className="small text-decoration-none">View report</Link>
            </div>
            <div className="table-responsive">
              <table className="table sp-table">
                <thead>
                  <tr>
                    <th>Product</th>
                    <th>Location</th>
                    <th className="text-end">Qty / Min</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {lowStock.slice(0, 6).map((row) => (
                    <tr key={row.id}>
                      <td>
                        <Link to={`/products/${row.productId}`} className="fw-medium text-decoration-none text-dark">
                          {row.productName}
                        </Link>
                        <div><span className="sp-tag-mono">{row.sku}</span></div>
                      </td>
                      <td>{row.locationName}</td>
                      <td className="text-end tabular-nums">
                        <span className="fw-semibold text-danger">{row.quantity}</span>
                        <span className="text-muted"> / {row.minimumStockLevel}</span>
                      </td>
                      <td><StatusBadge status={row.quantity === 0 ? 'CANCELLED' : 'LOW_STOCK'} /></td>
                    </tr>
                  ))}
                  {!lowStock.length && (
                    <tr><td colSpan={4} className="text-center text-muted py-4">All inventory balances are above minimum thresholds.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      {/* Recent Transactions & Movements */}
      <div className="row g-4">
        <div className="col-lg-4">
          <div className="sp-card h-100">
            <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h5 className="sp-headline fw-bold mb-0 fs-6">Recent purchases</h5>
              <Link to="/purchases" className="small text-decoration-none">View all</Link>
            </div>
            <ul className="list-group list-group-flush">
              {(summary?.recentPurchases || []).map((p) => (
                <li key={p.id} className="list-group-item d-flex justify-content-between align-items-center">
                  <div>
                    <div className="sp-mono fw-medium">{p.purchaseNumber}</div>
                    <div className="text-muted small">{p.supplierName} · {p.locationName}</div>
                  </div>
                  <div className="text-end">
                    <div className="fw-semibold tabular-nums small">{formatCurrency(p.totalAmount)}</div>
                    <StatusBadge status={p.status} />
                  </div>
                </li>
              ))}
              {!(summary?.recentPurchases || []).length && (
                <li className="list-group-item text-center text-muted py-4 small">No purchases yet.</li>
              )}
            </ul>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="sp-card h-100">
            <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h5 className="sp-headline fw-bold mb-0 fs-6">Recent stock-outs</h5>
              <Link to="/stock-out" className="small text-decoration-none">View all</Link>
            </div>
            <ul className="list-group list-group-flush">
              {(summary?.recentStockOuts || []).map((s) => (
                <li key={s.id} className="list-group-item d-flex justify-content-between align-items-center">
                  <div>
                    <div className="sp-mono fw-medium">{s.stockOutNumber}</div>
                    <div className="text-muted small">{s.locationName} · {s.reason || 'Stock-out'}</div>
                  </div>
                  <StatusBadge status={s.status} />
                </li>
              ))}
              {!(summary?.recentStockOuts || []).length && (
                <li className="list-group-item text-center text-muted py-4 small">No stock-outs yet.</li>
              )}
            </ul>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="sp-card h-100">
            <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
              <h5 className="sp-headline fw-bold mb-0 fs-6">Recent transfers</h5>
              <Link to="/transfers" className="small text-decoration-none">View all</Link>
            </div>
            <ul className="list-group list-group-flush">
              {(summary?.recentTransfers || []).map((t) => (
                <li key={t.id} className="list-group-item d-flex justify-content-between align-items-center">
                  <div>
                    <div className="sp-mono fw-medium">{t.transferNumber}</div>
                    <div className="text-muted small">{t.sourceLocationName} → {t.destinationLocationName}</div>
                  </div>
                  <StatusBadge status={t.status} />
                </li>
              ))}
              {!(summary?.recentTransfers || []).length && (
                <li className="list-group-item text-center text-muted py-4 small">No transfers yet.</li>
              )}
            </ul>
          </div>
        </div>
      </div>

      {/* Recent Stock Movement Ledger */}
      <div className="sp-card mt-4">
        <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
          <h5 className="sp-headline fw-bold mb-0 fs-6">Recent stock movements</h5>
          <Link to="/inventory" className="small text-decoration-none">Open inventory</Link>
        </div>
        <div className="table-responsive">
          <table className="table sp-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Product</th>
                <th>Type</th>
                <th>Serial</th>
                <th>Source → Destination</th>
                <th className="text-end">Change</th>
                <th>By</th>
              </tr>
            </thead>
            <tbody>
              {movements.map((m) => (
                <tr key={m.id}>
                  <td className="small text-muted tabular-nums">{formatDateTime(m.movementDate)}</td>
                  <td>
                    <div className="fw-medium">{m.productName}</div>
                    <span className="sp-tag-mono">{m.sku}</span>
                  </td>
                  <td><span className="sp-badge sp-badge-neutral">{m.movementType}</span></td>
                  <td>{m.serialNumber ? <span className="sp-tag-mono">{m.serialNumber}</span> : <span className="text-muted">—</span>}</td>
                  <td className="small">{m.sourceLocationName || '—'} → {m.destinationLocationName || '—'}</td>
                  <td className={`text-end fw-semibold tabular-nums ${m.quantityChange >= 0 ? 'text-success' : 'text-danger'}`}>
                    {m.quantityChange >= 0 ? `+${m.quantityChange}` : m.quantityChange}
                  </td>
                  <td className="small text-muted">{m.createdByName}</td>
                </tr>
              ))}
              {!movements.length && (
                <tr><td colSpan={7} className="text-center text-muted py-4">No stock movements recorded yet.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
