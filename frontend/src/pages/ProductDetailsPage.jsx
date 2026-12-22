import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatCurrency, formatDateTime } from '../components/Common';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function ProductDetailsPage() {
  const { id } = useParams();
  const { isAdmin } = useAuth();
  const { notify } = useToast();

  const [product, setProduct] = useState(null);
  const [serials, setSerials] = useState([]);
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);

  const [barcodeForm, setBarcodeForm] = useState({ barcodeValue: '', barcodeType: 'EAN_13' });
  const [openingForm, setOpeningForm] = useState({ locationId: '', quantity: '1', serialText: '', notes: 'Opening stock' });

  const load = async () => {
    setLoading(true);
    try {
      const [pRes, lRes] = await Promise.all([api.get(`/products/${id}`), api.get('/locations')]);
      const p = pRes.data.data;
      setProduct(p);
      setLocations(lRes.data.data || []);
      if (p.trackingType === 'SERIALIZED') {
        const sRes = await api.get(`/products/${id}/serials`);
        setSerials(sRes.data.data || []);
      }
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [id]);

  const handleAddBarcode = async (e) => {
    e.preventDefault();
    if (!barcodeForm.barcodeValue.trim()) return;
    try {
      await api.post('/barcodes', {
        productId: Number(id),
        barcodeValue: barcodeForm.barcodeValue.trim(),
        barcodeType: barcodeForm.barcodeType,
      });
      notify('Barcode registered.');
      setBarcodeForm({ ...barcodeForm, barcodeValue: '' });
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  const handleDeleteBarcode = async (barcodeId) => {
    try {
      await api.delete(`/barcodes/${barcodeId}`);
      notify('Barcode removed.');
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  const handleOpeningStock = async (e) => {
    e.preventDefault();
    if (!openingForm.locationId) {
      notify('Select a location.', 'warning');
      return;
    }
    const serialNumbers = openingForm.serialText
      .split(/[\n,]+/)
      .map((s) => s.trim())
      .filter(Boolean);
    try {
      await api.post('/inventory/opening-stock', {
        productId: Number(id),
        locationId: Number(openingForm.locationId),
        quantity: Number(openingForm.quantity),
        serialNumbers: product.trackingType === 'SERIALIZED' ? serialNumbers : [],
        notes: openingForm.notes,
      });
      notify('Opening stock recorded.');
      setOpeningForm({ ...openingForm, serialText: '' });
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  if (loading) return <LoadingSpinner />;
  if (!product) return <div className="alert alert-warning">Product not found.</div>;

  return (
    <div>
      <PageHeader
        title={product.productName}
        subtitle={`SKU: ${product.sku} · ${product.categoryName}${product.brandName ? ` · ${product.brandName}` : ''}`}
        actions={
          <>
            <Link to="/products" className="btn btn-sp-secondary">Back</Link>
            {isAdmin && (
              <Link to={`/products/${product.id}/edit`} className="btn btn-sp-primary">
                <i className="bi bi-pencil me-1" /> Edit
              </Link>
            )}
          </>
        }
      />

      <div className="row g-4">
        <div className="col-lg-5">
          <div className="sp-card p-4 mb-4">
            <h6 className="sp-headline fw-bold mb-3">Specifications</h6>
            <div className="d-flex flex-wrap gap-2 mb-3">
              <StatusBadge status={product.active ? 'ACTIVE' : 'INACTIVE'} />
              <StatusBadge status={product.trackingType} />
              <span className="sp-tag-mono">{product.sku}</span>
            </div>
            <dl className="row small mb-0">
              <dt className="col-5 text-muted">Model</dt><dd className="col-7">{product.model || '—'}</dd>
              <dt className="col-5 text-muted">Purchase price</dt><dd className="col-7 tabular-nums">{formatCurrency(product.purchasePrice)}</dd>
              <dt className="col-5 text-muted">Selling price</dt><dd className="col-7 tabular-nums">{formatCurrency(product.sellingPrice)}</dd>
              <dt className="col-5 text-muted">Min stock level</dt><dd className="col-7 tabular-nums">{product.minimumStockLevel}</dd>
              <dt className="col-5 text-muted">Overall stock</dt><dd className="col-7 fw-bold fs-5 tabular-nums">{product.totalStock}</dd>
              <dt className="col-5 text-muted">Description</dt><dd className="col-7">{product.description || '—'}</dd>
            </dl>
          </div>

          <div className="sp-card p-4">
            <h6 className="sp-headline fw-bold mb-3">Product barcodes</h6>
            <form onSubmit={handleAddBarcode} className="row g-2 mb-3">
              <div className="col-6">
                <input
                  type="text"
                  className="form-control form-control-sm sp-mono"
                  placeholder="Barcode value"
                  value={barcodeForm.barcodeValue}
                  onChange={(e) => setBarcodeForm({ ...barcodeForm, barcodeValue: e.target.value })}
                  required
                />
              </div>
              <div className="col-4">
                <select
                  className="form-select form-select-sm"
                  value={barcodeForm.barcodeType}
                  onChange={(e) => setBarcodeForm({ ...barcodeForm, barcodeType: e.target.value })}
                >
                  <option value="EAN_13">EAN_13</option>
                  <option value="EAN_8">EAN_8</option>
                  <option value="UPC_A">UPC_A</option>
                  <option value="UPC_E">UPC_E</option>
                  <option value="CODE_128">CODE_128</option>
                  <option value="CODE_39">CODE_39</option>
                </select>
              </div>
              <div className="col-2">
                <button type="submit" className="btn btn-sm btn-sp-primary w-100">Add</button>
              </div>
            </form>

            <ul className="list-group list-group-flush">
              {(product.barcodes || []).map((b) => (
                <li key={b.id} className="list-group-item px-0 d-flex justify-content-between align-items-center">
                  <div>
                    <span className="sp-tag-mono">{b.barcodeValue}</span>
                    <span className="text-muted small ms-2">{b.barcodeType}</span>
                  </div>
                  <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => handleDeleteBarcode(b.id)}>
                    <i className="bi bi-trash" />
                  </button>
                </li>
              ))}
              {!(product.barcodes || []).length && <li className="list-group-item px-0 text-muted small">No barcodes mapped yet.</li>}
            </ul>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="sp-card mb-4">
            <div className="p-3 border-bottom"><h6 className="sp-headline fw-bold mb-0">Location-wise stock</h6></div>
            <div className="table-responsive">
              <table className="table sp-table">
                <thead>
                  <tr><th>Location</th><th>Type</th><th className="text-end">Available qty</th></tr>
                </thead>
                <tbody>
                  {(product.locationStocks || []).map((ls) => (
                    <tr key={ls.locationId}>
                      <td><div className="fw-medium">{ls.locationName}</div><span className="sp-tag-mono">{ls.locationCode}</span></td>
                      <td><StatusBadge status={ls.locationType} /></td>
                      <td className="text-end fw-bold tabular-nums">{ls.quantity}</td>
                    </tr>
                  ))}
                  {!(product.locationStocks || []).length && (
                    <tr><td colSpan={3} className="text-center text-muted py-4">No stock recorded at any location yet.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>

          {isAdmin && (
            <div className="sp-card p-4 mb-4">
              <h6 className="sp-headline fw-bold mb-3">Record opening stock</h6>
              <form onSubmit={handleOpeningStock} className="row g-2">
                <div className="col-md-5">
                  <select className="form-select form-select-sm" value={openingForm.locationId} onChange={(e) => setOpeningForm({ ...openingForm, locationId: e.target.value })} required>
                    <option value="">Select location</option>
                    {locations.filter((l) => l.active).map((l) => <option key={l.id} value={l.id}>{l.locationName}</option>)}
                  </select>
                </div>
                <div className="col-md-3">
                  <input type="number" min="1" className="form-control form-control-sm" value={openingForm.quantity} onChange={(e) => setOpeningForm({ ...openingForm, quantity: e.target.value })} required />
                </div>
                <div className="col-md-4">
                  <button type="submit" className="btn btn-sm btn-sp-primary w-100">Add opening stock</button>
                </div>
                {product.trackingType === 'SERIALIZED' && (
                  <div className="col-12 mt-2">
                    <textarea
                      className="form-control form-control-sm sp-mono"
                      rows="2"
                      placeholder="Enter exact serial numbers (comma or newline separated)"
                      value={openingForm.serialText}
                      onChange={(e) => setOpeningForm({ ...openingForm, serialText: e.target.value })}
                      required
                    />
                  </div>
                )}
              </form>
            </div>
          )}

          {product.trackingType === 'SERIALIZED' && (
            <div className="sp-card">
              <div className="p-3 border-bottom d-flex justify-content-between align-items-center">
                <h6 className="sp-headline fw-bold mb-0">Individual serialized units ({serials.length})</h6>
              </div>
              <div className="table-responsive">
                <table className="table sp-table">
                  <thead>
                    <tr><th>Serial number</th><th>Location</th><th>Status</th><th>Updated</th></tr>
                  </thead>
                  <tbody>
                    {serials.map((s) => (
                      <tr key={s.id}>
                        <td><span className="sp-tag-mono">{s.serialNumber}</span></td>
                        <td>{s.locationName || '—'}</td>
                        <td><StatusBadge status={s.status} /></td>
                        <td className="small text-muted">{formatDateTime(s.updatedAt)}</td>
                      </tr>
                    ))}
                    {!serials.length && (
                      <tr><td colSpan={4} className="text-center text-muted py-4">No serialized units registered yet.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
