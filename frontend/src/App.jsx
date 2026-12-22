import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import ProductsPage from './pages/ProductsPage';
import ProductFormPage from './pages/ProductFormPage';
import ProductDetailsPage from './pages/ProductDetailsPage';
import { MasterCrudPage } from './pages/MasterDataPages';
import InventoryPage from './pages/InventoryPage';
import { PurchasesPage, CreatePurchasePage } from './pages/PurchasesPage';
import StockOutPage from './pages/StockOutPage';
import TransfersPage from './pages/TransfersPage';
import AdjustmentsPage from './pages/AdjustmentsPage';
import BarcodeScannerPage from './pages/BarcodeScannerPage';
import ReportsPage from './pages/ReportsPage';
import UsersPage from './pages/UsersPage';

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route
              element={
                <ProtectedRoute>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route path="/" element={<DashboardPage />} />
              <Route path="/products" element={<ProductsPage />} />
              <Route path="/products/new" element={<ProtectedRoute adminOnly><ProductFormPage /></ProtectedRoute>} />
              <Route path="/products/:id" element={<ProductDetailsPage />} />
              <Route path="/products/:id/edit" element={<ProtectedRoute adminOnly><ProductFormPage /></ProtectedRoute>} />
              <Route path="/categories" element={<MasterCrudPage type="categories" />} />
              <Route path="/brands" element={<MasterCrudPage type="brands" />} />
              <Route path="/suppliers" element={<MasterCrudPage type="suppliers" />} />
              <Route path="/locations" element={<MasterCrudPage type="locations" />} />
              <Route path="/inventory" element={<InventoryPage />} />
              <Route path="/purchases" element={<PurchasesPage />} />
              <Route path="/purchases/new" element={<CreatePurchasePage />} />
              <Route path="/stock-out" element={<StockOutPage />} />
              <Route path="/transfers" element={<TransfersPage />} />
              <Route path="/adjustments" element={<AdjustmentsPage />} />
              <Route path="/barcode-scanner" element={<BarcodeScannerPage />} />
              <Route path="/reports" element={<ReportsPage />} />
              <Route path="/users" element={<ProtectedRoute adminOnly><UsersPage /></ProtectedRoute>} />
            </Route>
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  );
}
