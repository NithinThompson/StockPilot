import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatDateTime } from '../components/Common';
import { useToast } from '../context/ToastContext';

export default function InventoryPage() {
  const { notify } = useToast();
  const [tab, setTab] = useState('balances');
  const [locations, setLocations] = useState([]);
  const [locationId, setLocationId] = useState('');
  const [q, setQ] = useState('');
  const [rows, setRows] = useState([]);
  const [movements, setMovements] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [locRes, invRes, movRes] = await Promise.all([
        api.get('/locations'),
        api.get('/inventory', { params: { ...(locationId ? { locationId } : {}), ...(q.trim() ? { q: q.trim() } : {}) } }),
        api.get('/inventory/movements', { params: { ...(locationId ? { locationId } : {}), size: 50 } }),
      ]);
      setLocations(locRes.data.data || []);
      setRows(invRes.data.data || []);
      setMovements(movRes.data.data?.content || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [locationId]);

  return (
    <div>
      <PageHeader
        title="Inventory"
        subtitle="Real-time location-wise balances and immutable stock movement ledger."
        actions={
          <div className="sp-tabs">
            <button type="button" className={`sp-tab ${tab === 'balances' ? 'active' : ''}`} onClick={() => setTab('balances')}>Balances</button>
            <button type="button" className={`sp-tab ${tab === 'movements' ? 'active' : ''}`} onClick={() => setTab('movements')}>Movement history</button>
          </div>
        }
      />

      <div className="sp-card p-3 mb-4">
        <div className="row g-2 align-items-end">
          <div className="col-md-4">
            <label className="form-label small text-muted mb-1">Location</label>
            <select className="form-select form-select-sm" value={locationId} onChange={(e) => setLocationId(e.target.value)}>
              <option value="">All locations</option>
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName} ({l.locationType})</option>)}
            </select>
          </div>
          <div className="col-md-5">
            <label className="form-label small text-muted mb-1">Search product or SKU</label>
            <input type="search" className="form-control form-control-sm" value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search..." />
          </div>
          <div className="col-md-3 d-flex gap-2">
            <button type="button" className="btn btn-sm btn-sp-primary flex-grow-1" onClick={load}>Apply</button>
            <button type="button" className="btn btn-sm btn-sp-secondary" onClick={() => { setLocationId(''); setQ(''); }}>Reset</button>
          </div>
        </div>
      </div>

      <div className="sp-card">
        {loading ? <LoadingSpinner /> : tab === 'balances' ? (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead>
                <tr>
                  <th>Product / SKU</th>
                  <th>Category</th>
                  <th>Location</th>
                  <th>Tracking</th>
                  <th className="text-end">Available</th>
                  <th className="text-end">Min</th>
                  <th>Health</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((r) => (
                  <tr key={r.id}>
                    <td>
                      <Link to={`/products/${r.productId}`} className="fw-medium text-decoration-none text-dark">{r.productName}</Link>
                      <div><span className="sp-tag-mono">{r.sku}</span></div>
                    </td>
                    <td className="small">{r.categoryName}</td>
                    <td><div className="fw-medium">{r.locationName}</div><span className="small text-muted">{r.locationType}</span></td>
                    <td><StatusBadge status={r.trackingType} /></td>
                    <td className="text-end fw-bold tabular-nums">{r.quantity}</td>
                    <td className="text-end text-muted tabular-nums">{r.minimumStockLevel}</td>
                    <td><StatusBadge status={r.lowStock ? 'LOW_STOCK' : 'AVAILABLE'} /></td>
                  </tr>
                ))}
                {!rows.length && <tr><td colSpan={7} className="text-center text-muted py-4">No inventory records match this filter.</td></tr>}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>Product</th>
                  <th>Movement</th>
                  <th>Serial</th>
                  <th>Source → Destination</th>
                  <th className="text-end">Delta</th>
                  <th>Notes / User</th>
                </tr>
              </thead>
              <tbody>
                {movements.map((m) => (
                  <tr key={m.id}>
                    <td className="small text-muted tabular-nums">{formatDateTime(m.movementDate)}</td>
                    <td><div className="fw-medium">{m.productName}</div><span className="sp-tag-mono">{m.sku}</span></td>
                    <td><span className="sp-badge sp-badge-neutral">{m.movementType}</span></td>
                    <td>{m.serialNumber ? <span className="sp-tag-mono">{m.serialNumber}</span> : '—'}</td>
                    <td className="small">{m.sourceLocationName || '—'} → {m.destinationLocationName || '—'}</td>
                    <td className={`text-end fw-bold tabular-nums ${m.quantityChange >= 0 ? 'text-success' : 'text-danger'}`}>
                      {m.quantityChange >= 0 ? `+${m.quantityChange}` : m.quantityChange}
                    </td>
                    <td className="small"><div className="text-muted">{m.notes || '—'}</div><div style={{ fontSize: 11 }}>{m.createdByName}</div></td>
                  </tr>
                ))}
                {!movements.length && <tr><td colSpan={7} className="text-center text-muted py-4">No stock movements yet.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
