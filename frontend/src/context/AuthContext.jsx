import { createContext, useContext, useState, useCallback, useMemo } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('sp_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('sp_access_token'));

  const login = useCallback(async (username, password) => {
    const res = await api.post('/auth/login', { username, password });
    const data = res.data.data;
    localStorage.setItem('sp_access_token', data.accessToken);
    localStorage.setItem('sp_refresh_token', data.refreshToken);
    localStorage.setItem('sp_user', JSON.stringify(data.user));
    setToken(data.accessToken);
    setUser(data.user);
    return data.user;
  }, []);

  const logout = useCallback(async () => {
    try {
      await api.post('/auth/logout');
    } catch {
      // ignore logout network errors
    } finally {
      localStorage.removeItem('sp_access_token');
      localStorage.removeItem('sp_refresh_token');
      localStorage.removeItem('sp_user');
      setToken(null);
      setUser(null);
    }
  }, []);

  const isAdmin = useMemo(() => {
    return Boolean(user?.roles?.includes('ADMIN'));
  }, [user]);

  const value = useMemo(
    () => ({
      user,
      token,
      isAuthenticated: Boolean(token && user),
      isAdmin,
      login,
      logout,
    }),
    [user, token, isAdmin, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
