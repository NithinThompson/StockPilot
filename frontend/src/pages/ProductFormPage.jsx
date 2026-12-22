import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner } from '../components/Common';
import { useToast } from '../context/ToastContext';

export default function ProductFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { notify } = useToast();

  const [categories, setCategories] = useState([]);
  const [brands, setBrands] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    productName: '',
    sku: '',
    categoryId: '',
    brandId: '',
    model: '',
    description: '',
    purchasePrice: '0.00',
    sellingPrice: '0.00',
    minimumStockLevel: '5',
    trackingType: 'QUANTITY',
    active: true,
  });

  useEffect(() => {
    const load = async () => {
      try {
        const [catRes, brRes] = await Promise.all([api.get('/categories'), api.get('/brands')]);
        setCategories(catRes.data.data || []);
        setBrands(brRes.data.data || []);
        if (isEdit) {
          const pRes = await api.get(`/products/${id}`);
          const p = pRes.data.data;
          setForm({
            productName: p.productName || '',
            sku: p.sku || '',
            categoryId: String(p.categoryId || ''),
            brandId: p.brandId ? String(p.brandId) : '',
            model: p.model || '',
            description: p.description || '',
            purchasePrice: String(p.purchasePrice ?? '0.00'),
            sellingPrice: String(p.sellingPrice ?? '0.00'),
            minimumStockLevel: String(p.minimumStockLevel ?? '0'),
            trackingType: p.trackingType || 'QUANTITY',
            active: Boolean(p.active),
          });
        }
      } catch (err) {
        notify(extractErrorMessage(err), 'danger');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id, isEdit]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.productName.trim() || !form.sku.trim() || !form.categoryId) {
      notify('Product name, SKU, and category are required.', 'warning');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        productName: form.productName.trim(),
        sku: form.sku.trim().toUpperCase(),
        categoryId: Number(form.categoryId),
        brandId: form.brandId ? Number(form.brandId) : null,
        model: form.model.trim() || null,
        description: form.description.trim() || null,
        purchasePrice: Number(form.purchasePrice),
        sellingPrice: Number(form.sellingPrice),
        minimumStockLevel: Number(form.minimumStockLevel),
        trackingType: form.trackingType,
        active: form.active,
      };
      if (isEdit) {
        await api.put(`/products/${id}`, payload);
        notify('Product updated successfully.');
        navigate(`/products/${id}`);
      } else {
        const res = await api.post('/products', payload);
        notify('Product created successfully.');
        navigate(`/products/${res.data.data.id}`);
      }
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <PageHeader
        title={isEdit ? 'Edit product' : 'Add product'}
        subtitle="Configure catalog metadata, pricing, low-stock threshold, and tracking mode."
        actions={<Link to="/products" className="btn btn-sp-secondary">Back to products</Link>}
      />

      <div className="sp-card p-4" style={{ maxWidth: 860 }}>
        <form onSubmit={handleSubmit} className="row g-3">
          <div className="col-md-8">
            <label className="form-label fw-medium small">Product name *</label>
            <input
              type="text"
              className="form-control"
              value={form.productName}
              onChange={(e) => setForm({ ...form, productName: e.target.value })}
              placeholder="e.g. Samsung 55-inch 4K Smart LED TV"
              required
            />
          </div>
          <div className="col-md-4">
            <label className="form-label fw-medium small">SKU *</label>
            <input
              type="text"
              className="form-control sp-mono"
              value={form.sku}
              onChange={(e) => setForm({ ...form, sku: e.target.value.toUpperCase() })}
              placeholder="TV-SAM-55"
              required
            />
          </div>

          <div className="col-md-4">
            <label className="form-label fw-medium small">Category *</label>
            <select
              className="form-select"
              value={form.categoryId}
              onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
              required
            >
              <option value="">Select category</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.categoryName}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label fw-medium small">Brand</label>
            <select
              className="form-select"
              value={form.brandId}
              onChange={(e) => setForm({ ...form, brandId: e.target.value })}
            >
              <option value="">No brand</option>
              {brands.map((b) => <option key={b.id} value={b.id}>{b.brandName}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label className="form-label fw-medium small">Model</label>
            <input
              type="text"
              className="form-control"
              value={form.model}
              onChange={(e) => setForm({ ...form, model: e.target.value })}
              placeholder="e.g. UA55CU7700"
            />
          </div>

          <div className="col-md-3">
            <label className="form-label fw-medium small">Purchase price *</label>
            <input
              type="number"
              step="0.01"
              min="0"
              className="form-control tabular-nums"
              value={form.purchasePrice}
              onChange={(e) => setForm({ ...form, purchasePrice: e.target.value })}
              required
            />
          </div>
          <div className="col-md-3">
            <label className="form-label fw-medium small">Selling price *</label>
            <input
              type="number"
              step="0.01"
              min="0"
              className="form-control tabular-nums"
              value={form.sellingPrice}
              onChange={(e) => setForm({ ...form, sellingPrice: e.target.value })}
              required
            />
          </div>
          <div className="col-md-3">
            <label className="form-label fw-medium small">Min stock level *</label>
            <input
              type="number"
              min="0"
              className="form-control tabular-nums"
              value={form.minimumStockLevel}
              onChange={(e) => setForm({ ...form, minimumStockLevel: e.target.value })}
              required
            />
          </div>
          <div className="col-md-3">
            <label className="form-label fw-medium small">Tracking type *</label>
            <select
              className="form-select"
              value={form.trackingType}
              onChange={(e) => setForm({ ...form, trackingType: e.target.value })}
            >
              <option value="QUANTITY">QUANTITY (Bulk)</option>
              <option value="SERIALIZED">SERIALIZED (Per unit)</option>
            </select>
          </div>

          <div className="col-12">
            <label className="form-label fw-medium small">Description</label>
            <textarea
              className="form-control"
              rows="3"
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              placeholder="Optional technical specifications or storage notes"
            />
          </div>

          <div className="col-12">
            <div className="form-check form-switch">
              <input
                className="form-check-input"
                type="checkbox"
                id="prodActive"
                checked={form.active}
                onChange={(e) => setForm({ ...form, active: e.target.checked })}
              />
              <label className="form-check-label small" htmlFor="prodActive">
                Active (available for purchases, stock-outs, and transfers)
              </label>
            </div>
          </div>

          <div className="col-12 d-flex justify-content-end gap-2 pt-2 border-top">
            <Link to="/products" className="btn btn-sp-secondary">Cancel</Link>
            <button type="submit" className="btn btn-sp-primary" disabled={saving}>
              {saving ? 'Saving...' : isEdit ? 'Save changes' : 'Create product'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
