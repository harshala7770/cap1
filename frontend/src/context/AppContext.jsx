import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import { patientApi } from '../services/api.js';

const AppContext = createContext(null);

export function AppProvider({ children }) {
  const [selectedPatient, setSelectedPatient] = useState(null);
  const [toasts, setToasts] = useState([]);

  const toast = useCallback((msg, type = 'info', duration = 4000) => {
    const id = Date.now() + Math.random();
    setToasts(t => [...t, { id, msg, type }]);
    setTimeout(() => setToasts(t => t.filter(x => x.id !== id)), duration);
  }, []);

  const removeToast = useCallback(id => setToasts(t => t.filter(x => x.id !== id)), []);

  const selectPatient = useCallback(async (id) => {
    if (!id) { setSelectedPatient(null); return; }
    try {
      const res = await patientApi.overview(id);
      setSelectedPatient(res.data.data);
    } catch { /* patient load will handle error */ }
  }, []);

  return (
    <AppContext.Provider value={{ selectedPatient, setSelectedPatient, selectPatient, toast, toasts, removeToast }}>
      {children}
    </AppContext.Provider>
  );
}

export function useApp() {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used inside AppProvider');
  return ctx;
}
