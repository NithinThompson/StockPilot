export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="d-flex flex-column align-items-center justify-content-center py-5 text-muted">
      <div className="spinner-border text-primary mb-2" role="status" />
      <span className="small">{label}</span>
    </div>
  );
}

export function EmptyState({ icon = 'bi-inbox', title = 'No records found', subtitle = '', action = null }) {
  return (
    <div className="text-center py-5 px-3">
      <div
        className="d-inline-flex align-items-center justify-content-center rounded-circle mb-3"
        style={{ width: 52, height: 52, backgroundColor: 'var(--sp-surface-low)', color: 'var(--sp-text-muted)' }}
      >
        <i className={`bi ${icon} fs-4`} />
      </div>
      <h6 className="fw-semibold mb-1">{title}</h6>
      {subtitle && <p className="text-muted small mb-3">{subtitle}</p>}
      {action}
    </div>
  );
}

export function StatusBadge({ status }) {
  const map = {
    CONFIRMED: 'sp-badge-success',
    AVAILABLE: 'sp-badge-success',
    ACTIVE: 'sp-badge-success',
    DRAFT: 'sp-badge-warning',
    LOW_STOCK: 'sp-badge-warning',
    CANCELLED: 'sp-badge-danger',
    DEFECTIVE: 'sp-badge-danger',
    INACTIVE: 'sp-badge-neutral',
    SOLD: 'sp-badge-cobalt',
    SERIALIZED: 'sp-badge-teal',
    QUANTITY: 'sp-badge-cobalt',
    RETAIL: 'sp-badge-cobalt',
    WHOLESALE: 'sp-badge-teal',
    WAREHOUSE: 'sp-badge-neutral',
  };
  const cls = map[status] || 'sp-badge-neutral';
  return <span className={`sp-badge ${cls}`}>{status}</span>;
}

export function ConfirmModal({ show, title, message, confirmLabel = 'Confirm', variant = 'danger', onConfirm, onCancel }) {
  if (!show) return null;
  return (
    <div className="modal show d-block" style={{ backgroundColor: 'rgba(25,28,30,0.45)' }} role="dialog" aria-modal="true">
      <div className="modal-dialog modal-dialog-centered">
        <div className="modal-content border-0" style={{ borderRadius: '12px', boxShadow: 'var(--sp-shadow-modal)' }}>
          <div className="modal-header border-bottom-0 pb-0">
            <h5 className="modal-title sp-headline fw-bold">{title}</h5>
            <button type="button" className="btn-close" onClick={onCancel} aria-label="Close" />
          </div>
          <div className="modal-body text-muted">{message}</div>
          <div className="modal-footer border-top-0 pt-0">
            <button type="button" className="btn btn-sp-secondary" onClick={onCancel}>Cancel</button>
            <button
              type="button"
              className={`btn ${variant === 'danger' ? 'btn-danger' : 'btn-sp-primary'}`}
              onClick={onConfirm}
            >
              {confirmLabel}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export function PageHeader({ title, subtitle, actions = null }) {
  return (
    <div className="d-flex flex-column flex-md-row align-items-md-end justify-content-between gap-3 mb-4">
      <div>
        <h1 className="sp-headline fw-bold mb-1" style={{ fontSize: 28 }}>{title}</h1>
        {subtitle && <p className="text-muted mb-0">{subtitle}</p>}
      </div>
      {actions && <div className="d-flex flex-wrap align-items-center gap-2">{actions}</div>}
    </div>
  );
}

export function formatCurrency(value) {
  const num = Number(value || 0);
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(num);
}

export function formatDateTime(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}
