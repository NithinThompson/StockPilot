import { useEffect, useRef, useState } from 'react';
import { BrowserMultiFormatReader } from '@zxing/browser';

/**
 * Reusable Barcode Scanner Widget supporting:
 * - Camera scanning via @zxing/browser
 * - USB keyboard-wedge barcode scanners (focus input + Enter)
 * - Manual barcode entry
 */
export default function BarcodeScannerWidget({ onScan, autoFocusInput = true, placeholder = 'Scan with USB scanner or type barcode...' }) {
  const videoRef = useRef(null);
  const controlsRef = useRef(null);
  const lastScanRef = useRef({ value: '', time: 0 });
  const [cameraActive, setCameraActive] = useState(false);
  const [cameraError, setCameraError] = useState('');
  const [manualValue, setManualValue] = useState('');

  const emitScan = (raw) => {
    const val = (raw || '').trim();
    if (!val) return;
    const now = Date.now();
    // Prevent duplicate rapid-fire reads from camera
    if (lastScanRef.current.value === val && now - lastScanRef.current.time < 1500) {
      return;
    }
    lastScanRef.current = { value: val, time: now };
    onScan(val);
  };

  const stopCamera = () => {
    try {
      controlsRef.current?.stop();
    } catch {
      // ignore stop errors
    }
    controlsRef.current = null;
    setCameraActive(false);
  };

  const startCamera = async () => {
    setCameraError('');
    try {
      if (!navigator.mediaDevices?.getUserMedia) {
        setCameraError('Camera access is not supported in this browser. Use a USB scanner or manual entry.');
        return;
      }
      setCameraActive(true);
      const reader = new BrowserMultiFormatReader();
      controlsRef.current = await reader.decodeFromVideoDevice(
        undefined,
        videoRef.current,
        (result, error) => {
          if (result) {
            emitScan(result.getText());
          }
          if (error && error.name !== 'NotFoundException') {
            // transient frame decode errors are expected
          }
        }
      );
    } catch (err) {
      setCameraActive(false);
      setCameraError(
        err?.name === 'NotAllowedError'
          ? 'Camera permission denied. Allow camera access or use a USB scanner / manual input.'
          : 'Unable to start camera. Use a USB barcode scanner or type the barcode manually.'
      );
    }
  };

  useEffect(() => {
    return () => stopCamera();
  }, []);

  const handleManualSubmit = (e) => {
    e.preventDefault();
    if (manualValue.trim()) {
      emitScan(manualValue);
      setManualValue('');
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <form onSubmit={handleManualSubmit} className="input-group">
        <span className="input-group-text bg-white">
          <i className="bi bi-upc-scan text-primary" />
        </span>
        <input
          type="text"
          className="form-control sp-mono"
          placeholder={placeholder}
          value={manualValue}
          onChange={(e) => setManualValue(e.target.value)}
          autoFocus={autoFocusInput}
          aria-label="Barcode input"
        />
        <button type="submit" className="btn btn-sp-primary">Lookup</button>
        {!cameraActive ? (
          <button type="button" className="btn btn-sp-secondary d-inline-flex align-items-center gap-1" onClick={startCamera}>
            <i className="bi bi-camera-video" /> Camera
          </button>
        ) : (
          <button type="button" className="btn btn-outline-danger d-inline-flex align-items-center gap-1" onClick={stopCamera}>
            <i className="bi bi-stop-circle" /> Stop
          </button>
        )}
      </form>

      {cameraError && (
        <div className="alert alert-warning py-2 px-3 small mb-0 d-flex align-items-center gap-2">
          <i className="bi bi-exclamation-triangle-fill" />
          <span>{cameraError}</span>
        </div>
      )}

      {cameraActive && (
        <div className="sp-scanner-box">
          <video ref={videoRef} playsInline muted />
          <div
            className="position-absolute px-3 py-1 rounded-pill text-white small"
            style={{ bottom: 12, backgroundColor: 'rgba(0,0,0,0.65)' }}
          >
            Align barcode inside the frame (EAN-13, EAN-8, UPC, CODE-128, CODE-39)
          </div>
        </div>
      )}
    </div>
  );
}
