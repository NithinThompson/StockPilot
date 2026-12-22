import { useEffect, useState } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatDateTime } from '../components/Common';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function AdjustmentsPage() {
  const { isAdmin } = useAuth();
  const { notify } = useToast();
  const [locations, setLocations] = useState([]);
  const [products, setProducts] = useState([]);
  const [adjustments, setAdjustments] = useState([]);
  const [loading, setLoading] = useState(true);

  const [locationId, setLocationId] = useState('');
  const [productId, setProductId] = useState('');
  const [quantityChange, setQuantityChange] = useState('-1');
  const [reason, setReason] = useState('');
  const [serialText, setSerialText] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      const [l, p, a] = await Promise.all([
        api.get('/locations'),
        api.get('/products', { params: { size: 100 } }),
        api.get('/adjustments'),
      ]);
      setLocations((l.data.data || []).filter((x) => x.active));
      setProducts(p.data.data?.content || []);
      setAdjustments(a.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const selectedProduct = products.find((p) => String(p.id) === String(productId));

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.post('/adjustments', {
        locationId: Number(locationId),
        reason,
        confirmImmediately: true,
        items: [{
          productId: Number(productId),
          quantityChange: Number(quantityChange),
          serialNumbers: selectedProduct?.trackingType === 'SERIALIZED' ? serialText.split(/[\n,]+/).map((s) => s.trim()).filter(Boolean) : [],
        }],
      });
      notify('Stock adjustment recorded.');
      setReason('');
      setSerialText('');
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  return (
    <div>
      <PageHeader title="Stock adjustments" subtitle="Authorized corrections for damaged, missing, or miscounted stock." />

      {isAdmin && (
        <div className="sp-card p-4 mb-4">
          <h6 className="sp-headline fw-bold mb-3">Record adjustment</h6>
          <form onSubmit={handleSubmit} className="row g-3">
            <div className="col-md-3">
              <label className="form-label small fw-medium">Location *</label>
              <select className="form-select form-select-sm" value={locationId} onChange={(e) => setLocationId(e.target.value)} required>
                <option value="">Select location</option>
                {locations.map((l) => <option key={l.id} value={l.id}>{l.locationName}</option>)}
              </select>
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-medium">Product *</label>
              <select className="form-select form-select-sm" value={productId} onChange={(e) => setProductId(e.target.value)} required>
                <option value="">Select product</option>
                {products.map((p) => <option key={p.id} value={p.id}>{p.productName} ({p.trackingType})</option>)}
              </select>
            </div>
            <div className="col-md-2">
              <label className="form-label small fw-medium">Qty change *</label>
              <input type="number" className="form-control form-control-sm" value={quantityChange} onChange={(e) => setQuantityChange(e.target.value)} required />
            </div>
            <div className="col-md-3">
              <label className="form-label small fw-medium">Reason *</label>
              <input type="text" className="form-control form-control-sm" placeholder="e.g. Damaged in transit" value={reason} onChange={(e) => setReason(e.target.value)} required />
            </div>
            {selectedProduct?.trackingType === 'SERIALIZED' && (
              <div className="col-md-9">
                <input type="text" className="form-control form-control-sm sp-mono" placeholder="Exact serial number(s) being added (+) or marked defective (-)" value={serialText} onChange={(e) => setSerialText(e.target.value)} required />
              </div>
            )}
            <div className={selectedProduct?.trackingType === 'SERIALIZED' ? 'col-md-3 text-end' : 'col-12 text-end'}>
              <button type="submit" className="btn btn-sm btn-sp-primary">Apply adjustment</button>
            </div>
          </form>
        </div>
      )}

      <div className="sp-card">
        <div className="p-3 border-bottom"><h6 className="sp-headline fw-bold mb-0">Adjustment history</h6></div>
        {loading ? <LoadingSpinner /> : (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead><tr><th>Adjustment #</th><th>Location</th><th>Items</th><th>Reason</th><th>By</th><th>Date</th></tr></thead>
              <tbody>
                {adjustments.map((a) => (
                  <tr key={a.id}>
                    <td><span className="sp-tag-mono">{a.adjustmentNumber}</span></td>
                    <td>{a.locationName}</td>
                    <td className="small">{a.items?.map((i) => `${i.productName} (${i.quantityChange > 0 ? `+${i.quantityChange}` : i.quantityChange})`).join(', ')}</td>
                    <td className="small">{a.reason}</td>
                    <td className="small text-muted">{a.createdByName}</td>
                    <td className="small text-muted">{formatDateTime(a.adjustmentDate)}</td>
                  </tr>
                ))}
                {!adjustments.length && <tr><td colSpan={6} className="text-center text-muted py-4">No adjustments recorded yet.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
