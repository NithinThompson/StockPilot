import { useEffect, useState } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatCurrency, formatDateTime } from '../components/Common';
import { useToast } from '../context/ToastContext';

const REPORT_TABS = [
  { id: 'overall-stock', label: 'Overall stock' },
  { id: 'location-stock', label: 'Location-wise' },
  { id: 'product-stock', label: 'Product-wise' },
  { id: 'category-stock', label: 'Category-wise' },
  { id: 'low-stock', label: 'Low-stock' },
  { id: 'purchases', label: 'Purchases' },
  { id: 'stock-outs', label: 'Stock-outs' },
  { id: 'transfers', label: 'Transfers' },
  { id: 'adjustments', label: 'Adjustments' },
];

export default function ReportsPage() {
  const { notify } = useToast();
  const [active, setActive] = useState('overall-stock');
  const [locations, setLocations] = useState([]);
  const [locationId, setLocationId] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/locations').then((r) => setLocations(r.data.data || [])).catch(() => {});
  }, []);

  const load = async () => {
    setLoading(true);
    try {
      const params = {};
      if (locationId) params.locationId = locationId;
      if (from) params.from = from;
      if (to) params.to = to;
      const res = await api.get(`/reports/${active}`, { params });
      setRows(res.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [active, locationId]);

  const showDateFilter = ['purchases', 'stock-outs', 'transfers', 'adjustments'].includes(active);

  return (
    <div>
      <PageHeader title="Inventory reports" subtitle="Operational stock and transaction history reports with location and date filters." />

      <div className="mb-3 overflow-auto">
        <div className="sp-tabs">
          {REPORT_TABS.map((t) => (
            <button key={t.id} type="button" className={`sp-tab ${active === t.id ? 'active' : ''}`} onClick={() => setActive(t.id)}>
              {t.label}
            </button>
          ))}
        </div>
      </div>

      <div className="sp-card p-3 mb-4">
        <div className="row g-2 align-items-end">
          <div className="col-md-3">
            <label className="form-label small text-muted mb-1">Location</label>
            <select className="form-select form-select-sm" value={locationId} onChange={(e) => setLocationId(e.target.value)}>
              <option value="">All locations</option>
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName}</option>)}
            </select>
          </div>
          {showDateFilter && (
            <>
              <div className="col-md-3">
                <label className="form-label small text-muted mb-1">From date</label>
                <input type="date" className="form-control form-control-sm" value={from} onChange={(e) => setFrom(e.target.value)} />
              </div>
              <div className="col-md-3">
                <label className="form-label small text-muted mb-1">To date</label>
                <input type="date" className="form-control form-control-sm" value={to} onChange={(e) => setTo(e.target.value)} />
              </div>
            </>
          )}
          <div className="col-md-3 d-flex gap-2">
            <button type="button" className="btn btn-sm btn-sp-primary flex-grow-1" onClick={load}>Run report</button>
            <button type="button" className="btn btn-sm btn-sp-secondary" onClick={() => { setLocationId(''); setFrom(''); setTo(''); }}>Reset</button>
          </div>
        </div>
      </div>

      <div className="sp-card">
        {loading ? <LoadingSpinner /> : (
          <div className="table-responsive">
            {['overall-stock', 'location-stock', 'low-stock'].includes(active) && (
              <table className="table sp-table">
                <thead><tr><th>Product / SKU</th><th>Category</th><th>Location</th><th>Tracking</th><th className="text-end">Qty</th><th className="text-end">Min</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.id}>
                      <td><div className="fw-medium">{r.productName}</div><span className="sp-tag-mono">{r.sku}</span></td>
                      <td className="small">{r.categoryName}</td>
                      <td>{r.locationName}</td>
                      <td><StatusBadge status={r.trackingType} /></td>
                      <td className="text-end fw-bold tabular-nums">{r.quantity}</td>
                      <td className="text-end tabular-nums text-muted">{r.minimumStockLevel}</td>
                      <td><StatusBadge status={r.lowStock ? 'LOW_STOCK' : 'AVAILABLE'} /></td>
                    </tr>
                  ))}
                  {!rows.length && <tr><td colSpan={7} className="text-center text-muted py-4">No records found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'product-stock' && (
              <table className="table sp-table">
                <thead><tr><th>Product / SKU</th><th>Category</th><th>Tracking</th><th className="text-end">Total stock</th><th className="text-end">Min</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.productId}>
                      <td><div className="fw-medium">{r.productName}</div><span className="sp-tag-mono">{r.sku}</span></td>
                      <td>{r.categoryName}</td>
                      <td><StatusBadge status={r.trackingType} /></td>
                      <td className="text-end fw-bold tabular-nums">{r.totalStock}</td>
                      <td className="text-end text-muted tabular-nums">{r.minimumStockLevel}</td>
                      <td><StatusBadge status={r.lowStock ? 'LOW_STOCK' : 'AVAILABLE'} /></td>
                    </tr>
                  ))}
                  {!rows.length && <tr><td colSpan={6} className="text-center text-muted py-4">No records found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'category-stock' && (
              <table className="table sp-table">
                <thead><tr><th>Category</th><th className="text-end">SKU count</th><th className="text-end">Total units</th><th className="text-end">Low-stock entries</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.categoryName}>
                      <td className="fw-medium">{r.categoryName}</td>
                      <td className="text-end tabular-nums">{r.skuCount}</td>
                      <td className="text-end fw-bold tabular-nums">{r.totalUnits}</td>
                      <td className="text-end tabular-nums text-warning fw-semibold">{r.lowStockEntries}</td>
                    </tr>
                  ))}
                  {!rows.length && <tr><td colSpan={4} className="text-center text-muted py-4">No records found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'purchases' && (
              <table className="table sp-table">
                <thead><tr><th>Purchase #</th><th>Supplier</th><th>Location</th><th>Date</th><th className="text-end">Total</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.id}><td><span className="sp-tag-mono">{r.purchaseNumber}</span></td><td>{r.supplierName}</td><td>{r.locationName}</td><td className="small text-muted">{formatDateTime(r.purchaseDate)}</td><td className="text-end tabular-nums">{formatCurrency(r.totalAmount)}</td><td><StatusBadge status={r.status} /></td></tr>
                  ))}
                  {!rows.length && <tr><td colSpan={6} className="text-center text-muted py-4">No purchases found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'stock-outs' && (
              <table className="table sp-table">
                <thead><tr><th>Stock-Out #</th><th>Location</th><th>Reason</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.id}><td><span className="sp-tag-mono">{r.stockOutNumber}</span></td><td>{r.locationName}</td><td className="small">{r.reason || '—'}</td><td className="small text-muted">{formatDateTime(r.stockOutDate)}</td><td><StatusBadge status={r.status} /></td></tr>
                  ))}
                  {!rows.length && <tr><td colSpan={5} className="text-center text-muted py-4">No stock-outs found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'transfers' && (
              <table className="table sp-table">
                <thead><tr><th>Transfer #</th><th>Route</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.id}><td><span className="sp-tag-mono">{r.transferNumber}</span></td><td>{r.sourceLocationName} → {r.destinationLocationName}</td><td className="small text-muted">{formatDateTime(r.transferDate)}</td><td><StatusBadge status={r.status} /></td></tr>
                  ))}
                  {!rows.length && <tr><td colSpan={4} className="text-center text-muted py-4">No transfers found.</td></tr>}
                </tbody>
              </table>
            )}
            {active === 'adjustments' && (
              <table className="table sp-table">
                <thead><tr><th>Adjustment #</th><th>Location</th><th>Reason</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.id}><td><span className="sp-tag-mono">{r.adjustmentNumber}</span></td><td>{r.locationName}</td><td className="small">{r.reason}</td><td className="small text-muted">{formatDateTime(r.adjustmentDate)}</td><td><StatusBadge status={r.status} /></td></tr>
                  ))}
                  {!rows.length && <tr><td colSpan={5} className="text-center text-muted py-4">No adjustments found.</td></tr>}
                </tbody>
              </table>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
