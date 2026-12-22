import { useEffect, useState } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatDateTime } from '../components/Common';
import BarcodeScannerWidget from '../components/BarcodeScannerWidget';
import { useToast } from '../context/ToastContext';

export default function TransfersPage() {
  const { notify } = useToast();
  const [locations, setLocations] = useState([]);
  const [products, setProducts] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [loading, setLoading] = useState(true);

  const [sourceLocationId, setSourceLocationId] = useState('');
  const [destinationLocationId, setDestinationLocationId] = useState('');
  const [notes, setNotes] = useState('');
  const [items, setItems] = useState([]);
  const [saving, setSaving] = useState(false);

  const load = async () => {
    setLoading(true);
    try {
      const [l, p, t] = await Promise.all([
        api.get('/locations'),
        api.get('/products', { params: { active: true, size: 100 } }),
        api.get('/transfers'),
      ]);
      setLocations((l.data.data || []).filter((x) => x.active));
      setProducts(p.data.data?.content || []);
      setTransfers(t.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const addProduct = (product) => {
    if (!product || items.some((i) => i.productId === product.id)) return;
    setItems((prev) => [...prev, { productId: product.id, productName: product.productName, sku: product.sku, trackingType: product.trackingType, quantity: 1, serialText: '' }]);
  };

  const handleScan = async (val) => {
    try {
      const res = await api.get(`/barcodes/lookup/${encodeURIComponent(val)}`, { params: sourceLocationId ? { locationId: sourceLocationId } : {} });
      addProduct(res.data.data.product);
      notify(`Added ${res.data.data.product.productName}`);
    } catch (err) {
      notify(extractErrorMessage(err, `Barcode not found: ${val}`), 'warning');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!sourceLocationId || !destinationLocationId || !items.length) {
      notify('Select source, destination, and at least one product.', 'warning');
      return;
    }
    if (sourceLocationId === destinationLocationId) {
      notify('Source and destination locations must be different.', 'warning');
      return;
    }
    setSaving(true);
    try {
      await api.post('/transfers', {
        sourceLocationId: Number(sourceLocationId),
        destinationLocationId: Number(destinationLocationId),
        notes,
        confirmImmediately: true,
        items: items.map((i) => ({
          productId: i.productId,
          quantity: Number(i.quantity),
          serialNumbers: i.trackingType === 'SERIALIZED' ? i.serialText.split(/[\n,]+/).map((s) => s.trim()).filter(Boolean) : [],
        })),
      });
      notify('Atomic stock transfer completed.');
      setItems([]);
      setNotes('');
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <PageHeader title="Stock transfers" subtitle="Atomically move stock between retail, wholesale, and warehouse locations." />

      <div className="sp-card p-4 mb-4">
        <h6 className="sp-headline fw-bold mb-3">New stock transfer</h6>
        <div className="row g-3 mb-3">
          <div className="col-md-3">
            <label className="form-label small fw-medium">Source location *</label>
            <select className="form-select form-select-sm" value={sourceLocationId} onChange={(e) => setSourceLocationId(e.target.value)} required>
              <option value="">Select source</option>
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName}</option>)}
            </select>
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-medium">Destination location *</label>
            <select className="form-select form-select-sm" value={destinationLocationId} onChange={(e) => setDestinationLocationId(e.target.value)} required>
              <option value="">Select destination</option>
              {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName}</option>)}
            </select>
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-medium">Add product</label>
            <select className="form-select form-select-sm" defaultValue="" onChange={(e) => { addProduct(products.find((p) => String(p.id) === e.target.value)); e.target.value = ''; }}>
              <option value="">Select product...</option>
              {products.map((p) => <option key={p.id} value={p.id}>{p.productName} ({p.sku})</option>)}
            </select>
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-medium">Notes</label>
            <input type="text" className="form-control form-control-sm" value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Optional transfer note" />
          </div>
        </div>

        <BarcodeScannerWidget onScan={handleScan} autoFocusInput={false} placeholder="Scan product barcode to transfer..." />

        {items.length > 0 && (
          <form onSubmit={handleSubmit} className="mt-3 border-top pt-3">
            {items.map((item, idx) => (
              <div key={item.productId} className="row g-2 align-items-center mb-2">
                <div className="col-md-4"><span className="fw-medium">{item.productName}</span> <StatusBadge status={item.trackingType} /></div>
                <div className="col-md-2"><input type="number" min="1" className="form-control form-control-sm" value={item.quantity} onChange={(e) => setItems((prev) => prev.map((x, i) => i === idx ? { ...x, quantity: Number(e.target.value) } : x))} /></div>
                <div className="col-md-5">
                  {item.trackingType === 'SERIALIZED' ? (
                    <input type="text" className="form-control form-control-sm sp-mono" placeholder="Exact serial number(s), comma-separated" value={item.serialText} onChange={(e) => setItems((prev) => prev.map((x, i) => i === idx ? { ...x, serialText: e.target.value } : x))} required />
                  ) : <span className="small text-muted">Quantity transfer</span>}
                </div>
                <div className="col-md-1 text-end"><button type="button" className="btn btn-sm btn-outline-danger" onClick={() => setItems((prev) => prev.filter((_, i) => i !== idx))}><i className="bi bi-x-lg" /></button></div>
              </div>
            ))}
            <div className="text-end mt-3">
              <button type="submit" className="btn btn-sp-primary" disabled={saving}>{saving ? 'Transferring...' : 'Confirm transfer'}</button>
            </div>
          </form>
        )}
      </div>

      <div className="sp-card">
        <div className="p-3 border-bottom"><h6 className="sp-headline fw-bold mb-0">Transfer history</h6></div>
        {loading ? <LoadingSpinner /> : (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead><tr><th>Transfer #</th><th>Route</th><th>Items</th><th>Date</th><th>Status</th></tr></thead>
              <tbody>
                {transfers.map((t) => (
                  <tr key={t.id}>
                    <td><span className="sp-tag-mono">{t.transferNumber}</span></td>
                    <td className="fw-medium">{t.sourceLocationName} → {t.destinationLocationName}</td>
                    <td className="small">{t.items?.map((i) => `${i.productName} (×${i.quantity})`).join(', ')}</td>
                    <td className="small text-muted">{formatDateTime(t.transferDate)}</td>
                    <td><StatusBadge status={t.status} /></td>
                  </tr>
                ))}
                {!transfers.length && <tr><td colSpan={5} className="text-center text-muted py-4">No transfers recorded yet.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
