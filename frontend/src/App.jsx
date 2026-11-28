import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AppProvider } from './context/AppContext.jsx';
import { AuthProvider, useAuth } from './context/AuthContext.jsx';
import AppLayout from './components/layout/AppLayout.jsx';

import LoginPage        from './pages/LoginPage.jsx';
import SignupPage       from './pages/SignupPage.jsx';
import OverviewPage     from './pages/OverviewPage.jsx';
import PatientsPage     from './pages/PatientsPage.jsx';
import PatientDetailPage from './pages/PatientDetailPage.jsx';
import AssistantPage    from './pages/AssistantPage.jsx';
import TimelinePage     from './pages/TimelinePage.jsx';
import LabTrendsPage    from './pages/LabTrendsPage.jsx';
import EvidencePage     from './pages/EvidencePage.jsx';
import ContradictionsPage from './pages/ContradictionsPage.jsx';
import DocumentsPage    from './pages/DocumentsPage.jsx';
import SettingsPage     from './pages/SettingsPage.jsx';

function PrivateRoute({ children }) {
  const { isAuthenticated, loading } = useAuth();
  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#F5F7FA]">
        <div className="animate-pulse text-teal-600 text-sm">Loading…</div>
      </div>
    );
  }
  return isAuthenticated ? children : <Navigate to="/login" replace />;
}

function PublicRoute({ children }) {
  const { isAuthenticated, loading } = useAuth();
  if (loading) return null;
  return isAuthenticated ? <Navigate to="/" replace /> : children;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppProvider>
          <Routes>
            {/* Public auth routes */}
            <Route path="/login"  element={<PublicRoute><LoginPage /></PublicRoute>} />
            <Route path="/signup" element={<PublicRoute><SignupPage /></PublicRoute>} />

            {/* Protected app routes */}
            <Route element={<PrivateRoute><AppLayout /></PrivateRoute>}>
              <Route index                   element={<OverviewPage />} />
              <Route path="patients"         element={<PatientsPage />} />
              <Route path="patients/:id"     element={<PatientDetailPage />} />
              <Route path="assistant"        element={<AssistantPage />} />
              <Route path="assistant/:id"    element={<AssistantPage />} />
              <Route path="timeline"         element={<TimelinePage />} />
              <Route path="timeline/:id"     element={<TimelinePage />} />
              <Route path="lab-trends"       element={<LabTrendsPage />} />
              <Route path="lab-trends/:id"   element={<LabTrendsPage />} />
              <Route path="evidence"         element={<EvidencePage />} />
              <Route path="contradictions"   element={<ContradictionsPage />} />
              <Route path="documents"        element={<DocumentsPage />} />
              <Route path="settings"         element={<SettingsPage />} />
              <Route path="*"               element={<Navigate to="/" replace />} />
            </Route>
          </Routes>
        </AppProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
