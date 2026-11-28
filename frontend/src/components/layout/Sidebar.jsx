import { NavLink, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { useAuth } from '../../context/AuthContext.jsx';
import {
  LayoutDashboard, Users, MessageSquare, Clock, TrendingUp,
  Search, AlertTriangle, FileText, Settings,
  ChevronLeft, ChevronRight, Heart, LogOut, X, User
} from 'lucide-react';

const NAV = [
  { section: 'WORKSPACE', items: [
    { to: '/',          icon: LayoutDashboard, label: 'Overview' },
    { to: '/patients',  icon: Users,            label: 'Patients' },
    { to: '/assistant', icon: MessageSquare,    label: 'Clinical Assistant' },
  ]},
  { section: 'PATIENT ANALYSIS', items: [
    { to: '/timeline',       icon: Clock,         label: 'Timeline' },
    { to: '/lab-trends',     icon: TrendingUp,    label: 'Lab Trends' },
    { to: '/evidence',       icon: Search,        label: 'Evidence Explorer' },
    { to: '/contradictions', icon: AlertTriangle, label: 'Contradictions' },
  ]},
  { section: 'RECORDS', items: [
    { to: '/documents', icon: FileText, label: 'Documents' },
  ]},
];

export default function Sidebar({ open, onClose }) {
  const [collapsed, setCollapsed] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  const initials = user?.fullName
    ? user.fullName.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2)
    : (user?.username?.[0] || 'U').toUpperCase();

  const sidebarW = collapsed ? 'w-16' : 'w-64';

  return (
    <>
      {/* Mobile overlay */}
      {open && (
        <div className="fixed inset-0 bg-black/40 z-30 lg:hidden" onClick={onClose} />
      )}

      <aside className={`
        fixed top-0 left-0 h-full z-40 flex flex-col
        bg-[#142B4A] text-white transition-all duration-200
        ${sidebarW}
        ${open ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}
      `}>
        {/* Logo */}
        <div className="flex items-center justify-between px-4 py-4 border-b border-white/10 min-h-[64px]">
          <div className={`flex items-center gap-3 ${collapsed ? 'justify-center w-full' : ''}`}>
            <div className="w-8 h-8 bg-teal-500 rounded-lg flex items-center justify-center flex-shrink-0">
              <Heart className="h-4 w-4 text-white" />
            </div>
            {!collapsed && (
              <div className="overflow-hidden">
                <p className="text-sm font-bold leading-tight whitespace-nowrap">Clinical Evidence AI</p>
                <p className="text-[10px] text-white/50 leading-tight whitespace-nowrap">Patient Record Intelligence</p>
              </div>
            )}
          </div>
          <button onClick={onClose} className="lg:hidden text-white/60 hover:text-white p-1">
            <X className="h-4 w-4" />
          </button>
        </div>

        {/* Navigation */}
        <nav className="flex-1 overflow-y-auto py-4 px-2">
          {NAV.map(({ section, items }) => (
            <div key={section} className="mb-4">
              {!collapsed && (
                <p className="text-[10px] font-semibold text-white/40 uppercase tracking-widest px-3 mb-1">
                  {section}
                </p>
              )}
              {items.map(({ to, icon: Icon, label }) => (
                <NavLink
                  key={to}
                  to={to}
                  end={to === '/'}
                  onClick={onClose}
                  className={({ isActive }) =>
                    `flex items-center gap-3 px-3 py-2.5 rounded-lg mb-0.5 text-sm transition-colors group ${
                      isActive
                        ? 'bg-teal-600/80 text-white font-medium'
                        : 'text-white/70 hover:bg-white/10 hover:text-white'
                    } ${collapsed ? 'justify-center' : ''}`
                  }
                  title={collapsed ? label : undefined}
                >
                  <Icon className="h-4 w-4 flex-shrink-0" />
                  {!collapsed && <span className="truncate">{label}</span>}
                </NavLink>
              ))}
            </div>
          ))}
        </nav>

        {/* Bottom */}
        <div className="border-t border-white/10 p-2">
          <NavLink
            to="/settings"
            onClick={onClose}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm transition-colors mb-1 ${
                isActive ? 'bg-teal-600/80 text-white' : 'text-white/70 hover:bg-white/10 hover:text-white'
              } ${collapsed ? 'justify-center' : ''}`
            }
            title={collapsed ? 'Settings' : undefined}
          >
            <Settings className="h-4 w-4 flex-shrink-0" />
            {!collapsed && <span>Settings</span>}
          </NavLink>

          {/* User profile + logout */}
          {!collapsed && (
            <div className="mt-1 mx-1 p-3 bg-white/5 rounded-lg">
              <div className="flex items-center gap-2">
                <div className="w-7 h-7 bg-teal-600 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0">
                  {initials}
                </div>
                <div className="overflow-hidden flex-1 min-w-0">
                  <p className="text-xs font-medium text-white truncate">{user?.fullName || user?.username || 'User'}</p>
                  <p className="text-[10px] text-white/40 truncate">{user?.email || 'Research Workspace'}</p>
                </div>
                <button
                  onClick={handleLogout}
                  title="Sign out"
                  className="text-white/40 hover:text-red-400 transition-colors flex-shrink-0 p-1"
                >
                  <LogOut className="h-3.5 w-3.5" />
                </button>
              </div>
            </div>
          )}

          {collapsed && (
            <button
              onClick={handleLogout}
              title="Sign out"
              className="flex items-center justify-center w-full mt-1 py-2 text-white/40 hover:text-red-400 transition-colors"
            >
              <LogOut className="h-4 w-4" />
            </button>
          )}

          {/* Collapse toggle — desktop only */}
          <button
            onClick={() => setCollapsed(c => !c)}
            className="hidden lg:flex items-center justify-center w-full mt-2 py-2 text-white/40 hover:text-white/70 transition-colors"
          >
            {collapsed ? <ChevronRight className="h-4 w-4" /> : <ChevronLeft className="h-4 w-4" />}
          </button>
        </div>
      </aside>
    </>
  );
}
