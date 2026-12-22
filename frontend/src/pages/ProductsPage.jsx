import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, EmptyState, StatusBadge, formatCurrency } from '../components/Common';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function ProductsPage() {
  const { isAdmin } = useAuth();
  const { notify } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();

  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [brands, setBrands] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pageInfo, setPageInfo] = useState({ page: 0, totalPages: 0, totalElements: 0 });

  const [q, setQ] = useState(searchParams.get('q') || '');
  const [categoryId, setCategoryId] = useState('');
  const [brandId, setBrandId] = useState('');
  const [trackingType, setTrackingType] = useState('');
  const [page, setPage] = useState(0);

  useEffect(() => {
    Promise.all([api.get('/categories'), api.get('/brands')])
      .then(([c, b]) => {
        setCategories(c.data.data || []);
        setBrands(b.data.data || []);
      })
      .catch(() => {});
  }, []);

  const fetchProducts = async (targetPage = page) => {
    setLoading(true);
    try {
      const params = { page: targetPage, size: 15 };
      if (q.trim()) params.q = q.trim();
      if (categoryId) params.categoryId = categoryId;
      if (brandId) params.brandId = brandId;
      if (trackingType) params.trackingType = trackingType;
      const res = await api.get('/products', { params });
      const data = res.data.data;
      setProducts(data.content || []);
      setPageInfo({ page: data.page, totalPages: data.totalPages, totalElements: data.totalElements });
    } catch (err) {
      notify(extractErrorMessage(err, 'Failed to load products.'), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProducts(page);
  }, [page, categoryId, brandId, trackingType]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    setSearchParams(q.trim() ? { q: q.trim() } : {});
    fetchProducts(0);
  };

  const toggleStatus = async (product) => {
    try {
      await api.patch(`/products/${product.id}/status`, { active: !product.active });
      notify(`${product.productName} ${product.active ? 'deactivated' : 'activated'}.`);
      fetchProducts(page);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  return (
    <div>
      <PageHeader
        title="Products"
        subtitle={`${pageInfo.totalElements} catalog SKU(s) across quantity-based and serialized tracking.`}
        actions={
          isAdmin && (
            <Link to="/products/new" className="btn btn-sp-primary d-inline-flex align-items-center gap-2">
              <i className="bi bi-plus-lg" /> Add product
            </Link>
          )
        }
      />

      <div className="sp-card p-3 mb-4">
        <form onSubmit={handleSearch} className="row g-2 align-items-end">
          <div className="col-md-4">
            <label className="form-label small text-muted mb-1">Search name, SKU, model, or barcode</label>
            <input
              type="search"
              className="form-control form-control-sm"
              placeholder="e.g. Samsung TV or TV-SAM-001"
              value={q}
              onChange={(e) => setQ(e.target.value)}
            />
          </div>
          <div className="col-6 col-md-2">
            <label className="form-label small text-muted mb-1">Category</label>
            <select className="form-select form-select-sm" value={categoryId} onChange={(e) => { setCategoryId(e.target.value); setPage(0); }}>
              <option value="">All categories</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.categoryName}</option>)}
            </select>
          </div>
          <div className="col-6 col-md-2">
            <label className="form-label small text-muted mb-1">Brand</label>
            <select className="form-select form-select-sm" value={brandId} onChange={(e) => { setBrandId(e.target.value); setPage(0); }}>
              <option value="">All brands</option>
              {brands.map((b) => <option key={b.id} value={b.id}>{b.brandName}</option>)}
            </select>
          </div>
          <div className="col-6 col-md-2">
            <label className="form-label small text-muted mb-1">Tracking</label>
            <select className="form-select form-select-sm" value={trackingType} onChange={(e) => { setTrackingType(e.target.value); setPage(0); }}>
              <option value="">All types</option>
              <option value="QUANTITY">Quantity</option>
              <option value="SERIALIZED">Serialized</option>
            </select>
          </div>
          <div className="col-6 col-md-2 d-flex gap-2">
            <button type="submit" className="btn btn-sm btn-sp-primary flex-grow-1">Filter</button>
            <button
              type="button"
              className="btn btn-sm btn-sp-secondary"
              onClick={() => { setQ(''); setCategoryId(''); setBrandId(''); setTrackingType(''); setPage(0); setSearchParams({}); }}
            >
              Reset
            </button>
          </div>
        </form>
      </div>

      <div className="sp-card">
        {loading ? (
          <LoadingSpinner />
        ) : products.length === 0 ? (
          <EmptyState
            icon="bi-cpu"
            title="No products found"
            subtitle="Add your first electronics or home appliance product to get started."
            action={isAdmin && <Link to="/products/new" className="btn btn-sp-primary btn-sm">Add product</Link>}
          />
        ) : (
          <div className="table-responsive">
            <table className="table sp-table">
              <thead>
                <tr>
                  <th>Product / SKU</th>
                  <th>Category & Brand</th>
                  <th>Tracking</th>
                  <th className="text-end">Purchase</th>
                  <th className="text-end">Selling</th>
                  <th className="text-end">Stock</th>
                  <th>Status</th>
                  <th className="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                {products.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <Link to={`/products/${p.id}`} className="fw-semibold text-decoration-none text-dark">
                        {p.productName}
                      </Link>
                      <div className="d-flex align-items-center gap-2 mt-1">
                        <span className="sp-tag-mono">{p.sku}</span>
                        {p.model && <span className="text-muted small">{p.model}</span>}
                      </div>
                    </td>
                    <td>
                      <div>{p.categoryName}</div>
                      <div className="text-muted small">{p.brandName || '—'}</div>
                    </td>
                    <td><StatusBadge status={p.trackingType} /></td>
                    <td className="text-end tabular-nums">{formatCurrency(p.purchasePrice)}</td>
                    <td className="text-end tabular-nums">{formatCurrency(p.sellingPrice)}</td>
                    <td className="text-end tabular-nums">
                      <span className={`fw-bold ${p.totalStock <= p.minimumStockLevel ? 'text-danger' : ''}`}>
                        {p.totalStock}
                      </span>
                      <span className="text-muted small"> (min {p.minimumStockLevel})</span>
                    </td>
                    <td><StatusBadge status={p.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                    <td className="text-end">
                      <div className="btn-group btn-group-sm">
                        <Link to={`/products/${p.id}`} className="btn btn-outline-secondary" title="Details">
                          <i className="bi bi-eye" />
                        </Link>
                        {isAdmin && (
                          <>
                            <Link to={`/products/${p.id}/edit`} className="btn btn-outline-primary" title="Edit">
                              <i className="bi bi-pencil" />
                            </Link>
                            <button
                              type="button"
                              className={`btn ${p.active ? 'btn-outline-warning' : 'btn-outline-success'}`}
                              onClick={() => toggleStatus(p)}
                              title={p.active ? 'Deactivate' : 'Activate'}
                            >
                              <i className={`bi ${p.active ? 'bi-pause-circle' : 'bi-check-circle'}`} />
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {pageInfo.totalPages > 1 && (
          <div className="d-flex justify-content-between align-items-center p-3 border-top">
            <span className="small text-muted">
              Page {pageInfo.page + 1} of {pageInfo.totalPages} ({pageInfo.totalElements} items)
            </span>
            <div className="btn-group btn-group-sm">
              <button className="btn btn-sp-secondary" disabled={pageInfo.page === 0} onClick={() => setPage((p) => p - 1)}>
                Previous
              </button>
              <button className="btn btn-sp-secondary" disabled={pageInfo.page + 1 >= pageInfo.totalPages} onClick={() => setPage((p) => p + 1)}>
                Next
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
