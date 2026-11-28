import { useState, useEffect } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar.jsx';
import Topbar from './Topbar.jsx';
import ToastContainer from '../ui/ToastContainer.jsx';
import { useApp } from '../../context/AppContext.jsx';
import { healthApi } from '../../services/api.js';

export default function AppLayout() {
  const { toasts, removeToast } = useApp();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [systemStatus, setSystemStatus] = useState(null);

  useEffect(() => {
    healthApi.status().then(r => setSystemStatus(r.data.data)).catch(() => {});
    const iv = setInterval(() => {
      healthApi.status().then(r => setSystemStatus(r.data.data)).catch(() => {});
    }, 30000);
    return () => clearInterval(iv);
  }, []);

  return (
    <div className="flex h-screen bg-slate-50 overflow-hidden">
      <Sidebar open={sidebarOpen} onClose={() => setSidebarOpen(false)} />

      {/* Main area — offset for sidebar on desktop */}
      <div className="flex-1 flex flex-col min-w-0 lg:ml-64 transition-all duration-200">
        <Topbar onMenuClick={() => setSidebarOpen(true)} systemStatus={systemStatus} />

        {/* Disclaimer banner */}
        <div className="bg-amber-50 border-b border-amber-200 px-4 py-1.5 text-center text-xs text-amber-700 flex-shrink-0">
          ⚠️ <strong>Educational Prototype</strong> — Synthetic patient data only. Not for clinical use.
        </div>

        <main className="flex-1 overflow-y-auto">
          <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
            <Outlet context={{ systemStatus }} />
          </div>
        </main>
      </div>

      <ToastContainer toasts={toasts} onRemove={removeToast} />
    </div>
  );
}
