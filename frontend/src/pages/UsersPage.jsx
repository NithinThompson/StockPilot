import { useEffect, useState } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { PageHeader, LoadingSpinner, StatusBadge, formatDateTime } from '../components/Common';
import { useToast } from '../context/ToastContext';

export default function UsersPage() {
  const { notify } = useToast();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState({ fullName: '', username: '', email: '', password: '', role: 'STAFF' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get('/users');
      setUsers(res.data.data || []);
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await api.post('/users', form);
      notify('User created successfully.');
      setForm({ fullName: '', username: '', email: '', password: '', role: 'STAFF' });
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  const toggleActive = async (u) => {
    try {
      await api.put(`/users/${u.id}`, {
        fullName: u.fullName,
        email: u.email,
        role: u.roles?.[0] || 'STAFF',
        active: !u.active,
      });
      notify(`User ${u.active ? 'deactivated' : 'activated'}.`);
      load();
    } catch (err) {
      notify(extractErrorMessage(err), 'danger');
    }
  };

  return (
    <div>
      <PageHeader title="User management" subtitle="Manage Admin and Staff accounts with role-based access control." />
      <div className="row g-4">
        <div className="col-lg-4">
          <div className="sp-card p-4">
            <h6 className="sp-headline fw-bold mb-3">Create user account</h6>
            <form onSubmit={handleCreate} className="d-flex flex-column gap-3">
              <div>
                <label className="form-label small fw-medium">Full name *</label>
                <input type="text" className="form-control form-control-sm" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
              </div>
              <div>
                <label className="form-label small fw-medium">Username *</label>
                <input type="text" className="form-control form-control-sm" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required />
              </div>
              <div>
                <label className="form-label small fw-medium">Email</label>
                <input type="email" className="form-control form-control-sm" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div>
                <label className="form-label small fw-medium">Password (min 6 chars) *</label>
                <input type="password" className="form-control form-control-sm" minLength={6} value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
              </div>
              <div>
                <label className="form-label small fw-medium">Role *</label>
                <select className="form-select form-select-sm" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                  <option value="STAFF">STAFF</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
              <button type="submit" className="btn btn-sm btn-sp-primary">Create user</button>
            </form>
          </div>
        </div>
        <div className="col-lg-8">
          <div className="sp-card">
            {loading ? <LoadingSpinner /> : (
              <div className="table-responsive">
                <table className="table sp-table">
                  <thead><tr><th>User</th><th>Username</th><th>Role</th><th>Status</th><th>Created</th><th className="text-end">Action</th></tr></thead>
                  <tbody>
                    {users.map((u) => (
                      <tr key={u.id}>
                        <td><div className="fw-medium">{u.fullName}</div><div className="small text-muted">{u.email || '—'}</div></td>
                        <td><span className="sp-tag-mono">{u.username}</span></td>
                        <td><span className={`sp-badge ${u.roles?.includes('ADMIN') ? 'sp-badge-cobalt' : 'sp-badge-teal'}`}>{u.roles?.join(', ')}</span></td>
                        <td><StatusBadge status={u.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                        <td className="small text-muted">{formatDateTime(u.createdAt)}</td>
                        <td className="text-end">
                          <button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => toggleActive(u)}>
                            {u.active ? 'Deactivate' : 'Activate'}
                          </button>
                        </td>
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
