import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../services/api';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!username.trim() || !password) {
      setError('Please enter both username/email and password.');
      return;
    }
    setLoading(true);
    try {
      await login(username.trim(), password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid username or password.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="sp-auth-wrap">
      <header className="container d-flex align-items-center justify-content-between py-2" style={{ maxWidth: 1080 }}>
        <div className="d-flex align-items-center gap-2">
          <div className="sp-brand-mark">
            <i className="bi bi-box-seam-fill" />
          </div>
          <div>
            <div className="sp-headline fw-bold" style={{ fontSize: 16, lineHeight: 1.1 }}>STOCKPILOT</div>
            <div className="text-muted" style={{ fontSize: 11 }}>Inventory Ops</div>
          </div>
        </div>
        <div className="sp-badge sp-badge-neutral border">
          <span className="rounded-circle bg-success d-inline-block" style={{ width: 7, height: 7 }} />
          Spring Boot API · MySQL 8
        </div>
      </header>

      <main className="flex-grow-1 d-flex align-items-center justify-content-center py-4">
        <section className="sp-auth-card">
          <h1 className="sp-headline fw-bold mb-1" style={{ fontSize: 28 }}>Sign in to STOCKPILOT</h1>
          <p className="text-muted mb-4">
            Access multi-location stock balances, serial tracking, and inventory operations.
          </p>

          {error && (
            <div className="alert alert-danger py-2 px-3 small d-flex align-items-center gap-2" role="alert">
              <i className="bi bi-exclamation-circle-fill" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="d-flex flex-column gap-3" noValidate>
            <div>
              <label htmlFor="login-username" className="form-label fw-medium small">Username or work email</label>
              <input
                id="login-username"
                type="text"
                className="form-control"
                placeholder="admin or admin@stockpilot.io"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                autoFocus
                style={{ backgroundColor: 'var(--sp-surface-low)', height: 42 }}
              />
            </div>

            <div>
              <label htmlFor="login-password" className="form-label fw-medium small">Password</label>
              <div className="position-relative">
                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  className="form-control pe-5"
                  placeholder="Enter password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  style={{ backgroundColor: 'var(--sp-surface-low)', height: 42 }}
                />
                <button
                  type="button"
                  className="btn btn-link position-absolute text-muted p-1"
                  style={{ right: 8, top: '50%', transform: 'translateY(-50%)' }}
                  onClick={() => setShowPassword((v) => !v)}
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                >
                  <i className={`bi ${showPassword ? 'bi-eye-slash' : 'bi-eye'}`} />
                </button>
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-sp-primary w-100 py-2 mt-2 d-flex align-items-center justify-content-center gap-2"
              disabled={loading}
            >
              {loading ? (
                <>
                  <span className="spinner-border spinner-border-sm" role="status" />
                  Signing in...
                </>
              ) : (
                <>
                  <i className="bi bi-box-arrow-in-right" />
                  Sign in to workspace
                </>
              )}
            </button>
          </form>
        </section>
      </main>

      <footer className="container d-flex flex-wrap justify-content-between gap-2 text-muted small py-2" style={{ maxWidth: 1080 }}>
        <span>STOCKPILOT · Electronics &amp; Appliances Inventory System</span>
        <span>Role-Based Access Control (Admin &amp; Staff)</span>
      </footer>
    </div>
  );
}
