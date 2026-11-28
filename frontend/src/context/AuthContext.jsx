import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import api from '../services/api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);         // { username, email, fullName, role, userId }
  const [token, setToken] = useState(() => localStorage.getItem('cqa_token'));
  const [loading, setLoading] = useState(true);

  // Inject token into every axios request
  useEffect(() => {
    const id = api.interceptors.request.use(config => {
      const t = localStorage.getItem('cqa_token');
      if (t) config.headers.Authorization = `Bearer ${t}`;
      return config;
    });
    return () => api.interceptors.request.eject(id);
  }, []);

  // Auto-redirect on 401 or 403 (expired/invalid token)
  useEffect(() => {
    const id = api.interceptors.response.use(
      r => r,
      err => {
        const status = err.response?.status;
        const currentPath = window.location.pathname;
        const hasToken = !!localStorage.getItem('cqa_token');
        // 401 = unauthenticated, 403 = token rejected by backend
        if ((status === 401 || status === 403) && hasToken && currentPath !== '/login' && currentPath !== '/signup') {
          logout();
          window.location.href = '/login';
        }
        return Promise.reject(err);
      }
    );
    return () => api.interceptors.response.eject(id);
  }, []);

  // Restore session on mount
  useEffect(() => {
    const storedToken = localStorage.getItem('cqa_token');
    const storedUser  = localStorage.getItem('cqa_user');
    if (storedToken && storedUser) {
      try {
        setUser(JSON.parse(storedUser));
        setToken(storedToken);
      } catch { logout(); }
    }
    setLoading(false);
  }, []);

  const login = useCallback((tokenValue, userData) => {
    localStorage.setItem('cqa_token', tokenValue);
    localStorage.setItem('cqa_user', JSON.stringify(userData));
    setToken(tokenValue);
    setUser(userData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('cqa_token');
    localStorage.removeItem('cqa_user');
    setToken(null);
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, token, loading, login, logout, isAuthenticated: !!token && !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
