import { createContext, useContext, useState, useCallback } from 'react';

const ToastContext = createContext(null);

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const addToast = useCallback((message, variant = 'success') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, variant }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4000);
  }, []);

  const removeToast = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  return (
    <ToastContext.Provider value={{ notify: addToast }}>
      {children}
      <div className="sp-toast-stack" aria-live="polite">
        {toasts.map((t) => (
          <div
            key={t.id}
            className={`alert mb-0 shadow d-flex align-items-center justify-content-between gap-3 py-2 px-3 border-0 ${
              t.variant === 'danger'
                ? 'bg-danger text-white'
                : t.variant === 'warning'
                ? 'bg-warning text-dark'
                : 'bg-success text-white'
            }`}
            style={{ borderRadius: '8px' }}
            role="alert"
          >
            <div className="d-flex align-items-center gap-2">
              <i
                className={`bi ${
                  t.variant === 'danger'
                    ? 'bi-exclamation-circle-fill'
                    : t.variant === 'warning'
                    ? 'bi-exclamation-triangle-fill'
                    : 'bi-check-circle-fill'
                }`}
              />
              <span className="small fw-medium">{t.message}</span>
            </div>
            <button
              type="button"
              className="btn-close btn-close-white btn-sm"
              aria-label="Close"
              onClick={() => removeToast(t.id)}
            />
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const ctx = useContext(ToastContext);
  if (!ctx) throw new Error('useToast must be used inside ToastProvider');
  return ctx;
}
