import { useEffect, useState } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge } from '../components/Common';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export function MasterCrudPage({ type }) {
  const { isAdmin } = useAuth();
  const { notify } = useToast();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({});

  const config = {
    categories: { title: 'Categories', subtitle: 'Classify electronics and home appliances.', endpoint: '/categories', nameKey: 'categoryName', nameLabel: 'Category name' },
    brands: { title: 'Brands', subtitle: 'Manage manufacturers and OEM brands.', endpoint: '/brands', nameKey: 'brandName', nameLabel: 'Brand name' },
    suppliers: { title: 'Suppliers', subtitle: 'Maintain supplier contacts for incoming stock purchases.', endpoint: '/suppliers', nameKey: 'supplierName', nameLabel: 'Supplier name' },
    locations: { title: 'Locations', subtitle: 'Unified retail, wholesale, and warehouse locations.', endpoint: '/locations', nameKey: 'locationName', nameLabel: 'Location name' },
  }[type];

  const resetForm = () => {
    setEditing(null);
    if (type === 'locations') {
      setForm({ locationName: '', locationCode: '', locationType: 'WAREHOUSE', address: '', active: true });
    } else if (type === 'suppliers') {
      setForm({ supplierName: '', contactNumber: '', email: '', address: '', active: true });
    } else {
      setForm({ [config.nameKey]: '', description: '', active: true });
    }
  };

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get(config.endpoint);
      setItems(res.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    resetForm();
    load();
  }, [type]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editing) {
        await api.put(`${config.endpoint}/${editing.id}`, form);
        notify(`${config.title.slice(0, -1)} updated.`);
      } else {
        await api.post(config.endpoint, form);
        notify(`${config.title.slice(0, -1)} created.`);
      }
      resetForm();
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  const startEdit = (item) => {
    setEditing(item);
    setForm({ ...item });
  };

  return (
    <div>
      <PageHeader title={config.title} subtitle={config.subtitle} />

      <div className="row g-4">
        {isAdmin && (
          <div className="col-lg-4">
            <div className="sp-card p-4">
              <h6 className="sp-headline fw-bold mb-3">{editing ? `Edit ${config.nameLabel.toLowerCase()}` : `Add ${config.nameLabel.toLowerCase()}`}</h6>
              <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
                <div>
                  <label className="form-label small fw-medium">{config.nameLabel} *</label>
                  <input
                    type="text"
                    className="form-control form-control-sm"
                    value={form[config.nameKey] || ''}
                    onChange={(e) => setForm({ ...form, [config.nameKey]: e.target.value })}
                    required
                  />
                </div>

                {type === 'locations' && (
                  <>
                    <div>
                      <label className="form-label small fw-medium">Location code *</label>
                      <input type="text" className="form-control form-control-sm sp-mono" value={form.locationCode || ''} onChange={(e) => setForm({ ...form, locationCode: e.target.value.toUpperCase() })} required />
                    </div>
                    <div>
                      <label className="form-label small fw-medium">Location type *</label>
                      <select className="form-select form-select-sm" value={form.locationType || 'WAREHOUSE'} onChange={(e) => setForm({ ...form, locationType: e.target.value })}>
                        <option value="RETAIL">RETAIL</option>
                        <option value="WHOLESALE">WHOLESALE</option>
                        <option value="WAREHOUSE">WAREHOUSE</option>
                      </select>
                    </div>
                    <div>
                      <label className="form-label small fw-medium">Address</label>
                      <textarea className="form-control form-control-sm" rows="2" value={form.address || ''} onChange={(e) => setForm({ ...form, address: e.target.value })} />
                    </div>
                  </>
                )}

                {type === 'suppliers' && (
                  <>
                    <div>
                      <label className="form-label small fw-medium">Contact number</label>
                      <input type="text" className="form-control form-control-sm" value={form.contactNumber || ''} onChange={(e) => setForm({ ...form, contactNumber: e.target.value })} />
                    </div>
                    <div>
                      <label className="form-label small fw-medium">Email</label>
                      <input type="email" className="form-control form-control-sm" value={form.email || ''} onChange={(e) => setForm({ ...form, email: e.target.value })} />
                    </div>
                    <div>
                      <label className="form-label small fw-medium">Address</label>
                      <textarea className="form-control form-control-sm" rows="2" value={form.address || ''} onChange={(e) => setForm({ ...form, address: e.target.value })} />
                    </div>
                  </>
                )}

                {(type === 'categories' || type === 'brands') && (
                  <div>
                    <label className="form-label small fw-medium">Description</label>
                    <textarea className="form-control form-control-sm" rows="2" value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} />
                  </div>
                )}

                <div className="form-check form-switch">
                  <input className="form-check-input" type="checkbox" id="mActive" checked={Boolean(form.active)} onChange={(e) => setForm({ ...form, active: e.target.checked })} />
                  <label className="form-check-label small" htmlFor="mActive">Active</label>
                </div>

                <div className="d-flex gap-2">
                  <button type="submit" className="btn btn-sm btn-sp-primary flex-grow-1">{editing ? 'Update' : 'Create'}</button>
                  {editing && <button type="button" className="btn btn-sm btn-sp-secondary" onClick={resetForm}>Cancel</button>}
                </div>
              </form>
            </div>
          </div>
        )}

        <div className={isAdmin ? 'col-lg-8' : 'col-12'}>
          <div className="sp-card">
            {loading ? <LoadingSpinner /> : (
              <div className="table-responsive">
                <table className="table sp-table">
                  <thead>
                    <tr>
                      <th>{config.nameLabel}</th>
                      {type === 'locations' && <><th>Code</th><th>Type</th><th className="text-end">Units</th></>}
                      {type === 'suppliers' && <><th>Contact</th><th>Email</th></>}
                      {(type === 'categories' || type === 'brands') && <th>Description</th>}
                      <th>Status</th>
                      {isAdmin && <th className="text-end">Action</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {items.map((item) => (
                      <tr key={item.id}>
                        <td className="fw-medium">{item[config.nameKey]}</td>
                        {type === 'locations' && (
                          <>
                            <td><span className="sp-tag-mono">{item.locationCode}</span></td>
                            <td><StatusBadge status={item.locationType} /></td>
                            <td className="text-end fw-semibold tabular-nums">{item.totalUnits ?? 0}</td>
                          </>
                        )}
                        {type === 'suppliers' && (
                          <>
                            <td className="small">{item.contactNumber || '—'}</td>
                            <td className="small">{item.email || '—'}</td>
                          </>
                        )}
                        {(type === 'categories' || type === 'brands') && (
                          <td className="small text-muted">{item.description || '—'}</td>
                        )}
                        <td><StatusBadge status={item.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                        {isAdmin && (
                          <td className="text-end">
                            <button type="button" className="btn btn-sm btn-outline-primary" onClick={() => startEdit(item)}>Edit</button>
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
