import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, StatusBadge, formatCurrency } from '../components/Common';
import BarcodeScannerWidget from '../components/BarcodeScannerWidget';
import { useToast } from '../context/ToastContext';

export default function BarcodeScannerPage() {
  const { notify } = useToast();
  const [locations, setLocations] = useState([]);
  const [locationId, setLocationId] = useState('');
  const [result, setResult] = useState(null);
  const [serialQuery, setSerialQuery] = useState('');
  const [serialResult, setSerialResult] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/locations').then((res) => setLocations(res.data.data || [])).catch(() => {});
  }, []);

  const handleScan = async (value) => {
    setError('');
    setResult(null);
    setSerialResult(null);
    try {
      const res = await api.get(`/barcodes/lookup/${encodeURIComponent(value)}`, {
        params: locationId ? { locationId } : {},
      });
      setResult(res.data.data);
      notify(`Matched: ${res.data.data.product.productName}`);
    } catch (err) {
      setError(extractErrorMessage(err, `No product mapped to barcode "${value}".`));
    }
  };

  const handleSerialLookup = async (e) => {
    e.preventDefault();
    if (!serialQuery.trim()) return;
    setError('');
    setSerialResult(null);
    try {
      const res = await api.get(`/inventory/serials/lookup/${encodeURIComponent(serialQuery.trim())}`);
      setSerialResult(res.data.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Serial number not found.'));
    }
  };

  return (
    <div>
      <PageHeader
        title="Barcode & serial lookup"
        subtitle="Use a device camera (@zxing/browser), USB scanner, or manual entry. Product barcodes identify models; serial numbers identify individual units."
      />

      <div className="row g-4">
        <div className="col-lg-7">
          <div className="sp-card p-4 mb-4">
            <div className="row g-2 mb-3 align-items-end">
              <div className="col-md-6">
                <label className="form-label small fw-medium mb-1">Active location context</label>
                <select className="form-select form-select-sm" value={locationId} onChange={(e) => setLocationId(e.target.value)}>
                  <option value="">All locations</option>
                  {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName} ({l.locationType})</option>)}
                </select>
              </div>
            </div>
            <BarcodeScannerWidget onScan={handleScan} />
          </div>

          {error && (
            <div className="alert alert-warning d-flex align-items-center gap-2">
              <i className="bi bi-exclamation-triangle-fill" />
              <span>{error}</span>
            </div>
          )}

          {result && (
            <div className="sp-card p-4">
              <div className="d-flex justify-content-between align-items-start gap-2 mb-3">
                <div>
                  <h5 className="sp-headline fw-bold mb-1">{result.product.productName}</h5>
                  <div className="d-flex flex-wrap gap-2">
                    <span className="sp-tag-mono">{result.product.sku}</span>
                    <StatusBadge status={result.product.trackingType} />
                    <span className="sp-badge sp-badge-neutral">{result.barcode.barcodeType}: {result.barcode.barcodeValue}</span>
                  </div>
                </div>
                <Link to={`/products/${result.product.id}`} className="btn btn-sm btn-sp-primary">Open product</Link>
              </div>

              <div className="row g-3 mb-3">
                <div className="col-4"><div className="p-2 rounded bg-light"><div className="small text-muted">Total stock</div><div className="fs-4 fw-bold tabular-nums">{result.product.totalStock}</div></div></div>
                <div className="col-4"><div className="p-2 rounded bg-light"><div className="small text-muted">Purchase price</div><div className="fw-semibold tabular-nums mt-1">{formatCurrency(result.product.purchasePrice)}</div></div></div>
                <div className="col-4"><div className="p-2 rounded bg-light"><div className="small text-muted">Selling price</div><div className="fw-semibold tabular-nums mt-1">{formatCurrency(result.product.sellingPrice)}</div></div></div>
              </div>

              <div className="d-flex flex-wrap gap-2">
                <Link to="/purchases/new" className="btn btn-sm btn-sp-secondary">Create purchase</Link>
                <Link to="/stock-out" className="btn btn-sm btn-sp-secondary">Record stock-out</Link>
                <Link to="/transfers" className="btn btn-sm btn-sp-secondary">Transfer stock</Link>
              </div>

              {result.product.trackingType === 'SERIALIZED' && (
                <div className="mt-3 pt-3 border-top">
                  <div className="small fw-semibold mb-2">Available serialized units ({result.availableSerials.length})</div>
                  <div className="d-flex flex-wrap gap-2">
                    {result.availableSerials.map((s) => (
                      <span key={s.id} className="sp-tag-mono">{s.serialNumber} · {s.locationName}</span>
                    ))}
                    {!result.availableSerials.length && <span className="small text-muted">No available serials for this filter.</span>}
                  </div>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="col-lg-5">
          <div className="sp-card p-4">
            <h6 className="sp-headline fw-bold mb-2">Direct serial number lookup</h6>
            <p className="small text-muted mb-3">Look up an individual physical unit by its unique serial number.</p>
            <form onSubmit={handleSerialLookup} className="input-group mb-3">
              <input
                type="text"
                className="form-control sp-mono"
                placeholder="e.g. STV1001"
                value={serialQuery}
                onChange={(e) => setSerialQuery(e.target.value)}
              />
              <button type="submit" className="btn btn-sp-primary">Find unit</button>
            </form>

            {serialResult && (
              <div className="p-3 rounded" style={{ backgroundColor: 'var(--sp-surface-low)' }}>
                <div className="d-flex justify-content-between align-items-center mb-2">
                  <span className="sp-tag-mono fw-bold">{serialResult.serialNumber}</span>
                  <StatusBadge status={serialResult.status} />
                </div>
                <div className="fw-medium">{serialResult.productName}</div>
                <div className="small text-muted">SKU: {serialResult.sku}</div>
                <div className="small mt-1">Current location: <strong>{serialResult.locationName || 'None (Sold / Out)'}</strong></div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
