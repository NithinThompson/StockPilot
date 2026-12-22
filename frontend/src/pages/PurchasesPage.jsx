import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatCurrency, formatDateTime } from '../components/Common';
import BarcodeScannerWidget from '../components/BarcodeScannerWidget';
import { useToast } from '../context/ToastContext';

export function PurchasesPage() {
  const { notify } = useToast();
  const [purchases, setPurchases] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get('/purchases');
      setPurchases(res.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const confirmPurchase = async (id) => {
    try {
      await api.post(`/purchases/${id}/confirm`, { itemSerials: [] });
      notify('Purchase confirmed and inventory updated.');
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  return (
    <div>
      <PageHeader
        title="Purchases"
        subtitle="Record incoming stock from suppliers. No supplier payment or accounting entries."
        actions={
          <Link to="/purchases/new" className="btn btn-sp-primary d-inline-flex align-items-center gap-2">
            <i className="bi bi-plus-lg" /> Create purchase
          </Link>
        }
      />
      <div className="sp-card">
        {loading ? <LoadingSpinner /> : (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead><tr><th>Purchase #</th><th>Supplier</th><th>Location</th><th>Date</th><th className="text-end">Total</th><th>Status</th><th className="text-end">Action</th></tr></thead>
              <tbody>
                {purchases.map((p) => (
                  <tr key={p.id}>
                    <td><span className="sp-tag-mono">{p.purchaseNumber}</span></td>
                    <td className="fw-medium">{p.supplierName}</td>
                    <td>{p.locationName}</td>
                    <td className="small text-muted">{formatDateTime(p.purchaseDate)}</td>
                    <td className="text-end fw-semibold tabular-nums">{formatCurrency(p.totalAmount)}</td>
                    <td><StatusBadge status={p.status} /></td>
                    <td className="text-end">
                      {p.status === 'DRAFT' && (
                        <button type="button" className="btn btn-sm btn-sp-primary" onClick={() => confirmPurchase(p.id)}>Confirm</button>
                      )}
                    </td>
                  </tr>
                ))}
                {!purchases.length && <tr><td colSpan={7} className="text-center text-muted py-4">No purchases recorded yet.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

export function CreatePurchasePage() {
  const { notify } = useToast();
  const [suppliers, setSuppliers] = useState([]);
  const [locations, setLocations] = useState([]);
  const [products, setProducts] = useState([]);
  const [supplierId, setSupplierId] = useState('');
  const [locationId, setLocationId] = useState('');
  const [items, setItems] = useState([]);
  const [confirmImmediately, setConfirmImmediately] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    Promise.all([
      api.get('/suppliers'),
      api.get('/locations'),
      api.get('/products', { params: { active: true, size: 100 } }),
    ]).then(([s, l, p]) => {
      setSuppliers(s.data.data || []);
      setLocations((l.data.data || []).filter((x) => x.active));
      setProducts(p.data.data?.content || []);
    }).catch((err) => notify(extractErrorMessage(err), 'danger'));
  }, []);

  const addProductRow = (product) => {
    if (!product) return;
    if (items.some((i) => i.productId === product.id)) {
      setItems((prev) => prev.map((i) => i.productId === product.id ? { ...i, quantity: i.quantity + 1 } : i));
      return;
    }
    setItems((prev) => [
      ...prev,
      {
        productId: product.id,
        productName: product.productName,
        sku: product.sku,
        trackingType: product.trackingType,
        quantity: 1,
        unitPrice: Number(product.purchasePrice || 0),
        serialText: '',
      },
    ]);
  };

  const handleBarcodeScan = async (value) => {
    try {
      const res = await api.get(`/barcodes/lookup/${encodeURIComponent(value)}`);
      addProductRow(res.data.data.product);
      notify(`Added ${res.data.data.product.productName}`);
    } catch (err) {
      notify(extractErrorMessage(err, `Barcode not found: ${value}`), 'warning');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!supplierId || !locationId || items.length === 0) {
      notify('Select supplier, location, and add at least one product.', 'warning');
      return;
    }
    setSaving(true);
    try {
      await api.post('/purchases', {
        supplierId: Number(supplierId),
        locationId: Number(locationId),
        confirmImmediately,
        items: items.map((i) => ({
          productId: i.productId,
          quantity: Number(i.quantity),
          unitPrice: Number(i.unitPrice),
          serialNumbers: i.trackingType === 'SERIALIZED'
            ? i.serialText.split(/[\n,]+/).map((s) => s.trim()).filter(Boolean)
            : [],
        })),
      });
      notify(confirmImmediately ? 'Purchase confirmed and stock increased.' : 'Purchase saved as draft.');
      window.location.href = '/purchases';
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setSaving(false);
    }
  };

  const grandTotal = items.reduce((sum, i) => sum + Number(i.quantity) * Number(i.unitPrice), 0);

  return (
    <div>
      <PageHeader
        title="Create purchase"
        subtitle="Scan product barcodes or select from catalog. Enter unique serial numbers for serialized items."
        actions={<Link to="/purchases" className="btn btn-sp-secondary">Back</Link>}
      />

      <div className="sp-card p-4 mb-4">
        <div className="row g-3 mb-3">
          <div className="col-md-4">
            <label className="form-label small fw-medium">Supplier *</label>
            <select className="form-select form-select-sm" value={supplierId} onChange={(e) => setSupplierId(e.target.value)} required>
              <option value="">Select supplier</option>
              {suppliers.filter((s) => s.active).map((s) => <option key={s.id} value={s.id}>{s.supplierName}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-medium">Receiving location *</label>
            <select className="form-select form-select-sm" value={locationId} onChange={(e) => setLocationId(e.target.value)} required>
              <option value="">Select location</option>
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName} ({l.locationType})</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-medium">Quick add product</label>
            <select className="form-select form-select-sm" defaultValue="" onChange={(e) => { const p = products.find((x) => String(x.id) === e.target.value); addProductRow(p); e.target.value = ''; }}>
              <option value="">Choose product...</option>
              {products.map((p) => <option key={p.id} value={p.id}>{p.productName} ({p.sku})</option>)}
            </select>
          </div>
        </div>
        <BarcodeScannerWidget onScan={handleBarcodeScan} autoFocusInput={false} placeholder="Scan product barcode to add line item..." />
      </div>

      <form onSubmit={handleSubmit} className="sp-card">
        <div className="table-responsive">
          <table className="table sp-table">
            <thead><tr><th>Product</th><th>Tracking</th><th style={{ width: 100 }}>Qty</th><th style={{ width: 130 }}>Unit price</th><th>Serial numbers (if serialized)</th><th className="text-end">Subtotal</th><th /></tr></thead>
            <tbody>
              {items.map((item, idx) => (
                <tr key={item.productId}>
                  <td><div className="fw-medium">{item.productName}</div><span className="sp-tag-mono">{item.sku}</span></td>
                  <td><StatusBadge status={item.trackingType} /></td>
                  <td><input type="number" min="1" className="form-control form-control-sm tabular-nums" value={item.quantity} onChange={(e) => setItems((prev) => prev.map((x, i) => i === idx ? { ...x, quantity: Number(e.target.value) } : x))} /></td>
                  <td><input type="number" step="0.01" min="0" className="form-control form-control-sm tabular-nums" value={item.unitPrice} onChange={(e) => setItems((prev) => prev.map((x, i) => i === idx ? { ...x, unitPrice: Number(e.target.value) } : x))} /></td>
                  <td>
                    {item.trackingType === 'SERIALIZED' ? (
                      <textarea className="form-control form-control-sm sp-mono" rows="1" placeholder="SN1, SN2..." value={item.serialText} onChange={(e) => setItems((prev) => prev.map((x, i) => i === idx ? { ...x, serialText: e.target.value } : x))} required={confirmImmediately} />
                    ) : <span className="text-muted small">Bulk quantity</span>}
                  </td>
                  <td className="text-end fw-semibold tabular-nums">{formatCurrency(item.quantity * item.unitPrice)}</td>
                  <td className="text-end"><button type="button" className="btn btn-sm btn-outline-danger" onClick={() => setItems((prev) => prev.filter((_, i) => i !== idx))}><i className="bi bi-trash" /></button></td>
                </tr>
              ))}
              {!items.length && <tr><td colSpan={7} className="text-center text-muted py-4">Add products using the dropdown or barcode scanner above.</td></tr>}
            </tbody>
          </table>
        </div>
        <div className="p-3 border-top d-flex flex-wrap justify-content-between align-items-center gap-3">
          <div className="form-check form-switch">
            <input className="form-check-input" type="checkbox" id="confirmNow" checked={confirmImmediately} onChange={(e) => setConfirmImmediately(e.target.checked)} />
            <label className="form-check-label small" htmlFor="confirmNow">Confirm immediately &amp; increase inventory</label>
          </div>
          <div className="d-flex align-items-center gap-3">
            <span className="fw-bold fs-5 tabular-nums">Total: {formatCurrency(grandTotal)}</span>
            <button type="submit" className="btn btn-sp-primary" disabled={saving}>{saving ? 'Saving...' : confirmImmediately ? 'Confirm purchase' : 'Save draft'}</button>
          </div>
        </div>
      </form>
    </div>
  );
}
