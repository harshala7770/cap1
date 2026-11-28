import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { healthApi, patientApi } from '../services/api.js';
import { patientName, calcAge } from '../utils/helpers.js';
import { useApp } from '../context/AppContext.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import {
  Users, FileText, Activity, Layers, Upload, MessageSquare,
  Clock, Search, RefreshCw, TrendingUp, AlertTriangle, Heart, Cpu
} from 'lucide-react';

function StatCard({ icon: Icon, label, value, color = 'teal', loading }) {
  const colors = {
    teal:   'text-teal-600 bg-teal-50',
    blue:   'text-blue-600 bg-blue-50',
    purple: 'text-purple-600 bg-purple-50',
    orange: 'text-orange-600 bg-orange-50',
    green:  'text-green-600 bg-green-50',
  };
  return (
    <div className="card-p">
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm text-slate-500 font-medium">{label}</span>
        <div className={`w-9 h-9 rounded-lg flex items-center justify-center ${colors[color]}`}>
          <Icon className="h-4 w-4" />
        </div>
      </div>
      {loading
        ? <div className="h-7 w-16 bg-slate-200 rounded animate-pulse" />
        : <p className="text-2xl font-bold text-slate-800">{value ?? '—'}</p>
      }
    </div>
  );
}

function StatusDot({ ok }) {
  return ok
    ? <span className="flex items-center gap-1.5 text-green-600 text-sm"><CheckCircle className="h-3.5 w-3.5" /> Connected</span>
    : <span className="flex items-center gap-1.5 text-red-500 text-sm"><XCircle className="h-3.5 w-3.5" /> Unavailable</span>;
}

export default function OverviewPage() {
  const navigate = useNavigate();
  const { selectPatient } = useApp();
  const { user } = useAuth();
  const [status, setStatus] = useState(null);
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const load = async () => {
    try {
      // Health status is a public endpoint — always fetch it independently
      const sRes = await healthApi.status();
      setStatus(sRes.data?.data || sRes.data);
    } catch {
      // health endpoint failed — leave status null
    }
    try {
      const pRes = await patientApi.list(0, 6, '');
      const content = pRes.data?.data?.content || pRes.data?.data || [];
      setPatients(Array.isArray(content) ? content : []);
    } catch {
      // patient list failed (e.g. auth error) — leave patients empty
      setPatients([]);
    }
    setLoading(false);
    setRefreshing(false);
  };

  useEffect(() => { load(); }, []);

  const refresh = () => { setRefreshing(true); load(); };

  const db = status?.database || {};
  const ai = status?.ai || {};
  const ds = status?.dataset || {};

  const stats = [
    { label: 'Total Patients',    value: db.patients,     icon: Users,     color: 'teal'   },
    { label: 'Conditions',        value: db.conditions,   icon: Activity,  color: 'purple' },
    { label: 'Medications',       value: db.medications,  icon: Heart,     color: 'green'  },
    { label: 'Lab Observations',  value: db.observations, icon: TrendingUp,color: 'blue'   },
    { label: 'Documents',         value: db.documents,    icon: FileText,  color: 'orange' },
    { label: 'Import Jobs',       value: status?.import?.totalJobs, icon: Layers, color: 'teal' },
  ];

  const actions = [
    { label: 'Search Patients',       icon: Search,       to: '/patients',    color: 'bg-teal-600 hover:bg-teal-700 text-white' },
    { label: 'Ask Clinical Question', icon: MessageSquare, to: '/assistant',  color: 'bg-[#142B4A] hover:bg-[#1a3760] text-white' },
    { label: 'View Timeline',         icon: Clock,        to: '/timeline',    color: 'bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200' },
    { label: 'Explore Evidence',      icon: Search,       to: '/evidence',    color: 'bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200' },
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-slate-800">Clinical Overview</h1>
          <p className="text-sm text-slate-500 mt-0.5">
            {user?.fullName ? `Welcome back, ${user.fullName.split(' ')[0]}.` : 'Welcome back.'}{' '}
            Explore patient records, evidence, and longitudinal clinical data.
          </p>
        </div>
        <button onClick={refresh} className="btn btn-secondary flex items-center gap-2 text-sm" disabled={refreshing}>
          <RefreshCw className={`h-3.5 w-3.5 ${refreshing ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
        {stats.map(s => (
          <StatCard key={s.label} {...s} loading={loading} />
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Quick Actions */}
        <div className="card-p space-y-3">
          <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
            <Cpu className="h-4 w-4 text-teal-600" /> Quick Actions
          </h2>
          <div className="space-y-2">
            {actions.map(a => (
              <button
                key={a.label}
                onClick={() => navigate(a.to)}
                className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${a.color}`}
              >
                <a.icon className="h-4 w-4 flex-shrink-0" />
                {a.label}
              </button>
            ))}
          </div>
        </div>

        {/* Recent Patients */}
        <div className="card-p space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
              <Users className="h-4 w-4 text-teal-600" /> Recent Patients
            </h2>
            <button onClick={() => navigate('/patients')} className="text-xs text-teal-600 hover:underline">View all</button>
          </div>
          {loading
            ? <div className="space-y-2">{[1,2,3,4].map(i => <div key={i} className="h-10 bg-slate-100 rounded animate-pulse" />)}</div>
            : patients.length === 0
              ? (
                <div className="text-center py-6">
                  <Upload className="h-8 w-8 text-slate-300 mx-auto mb-2" />
                  <p className="text-sm text-slate-500">No patients yet.</p>
                  <button onClick={() => navigate('/import')} className="text-xs text-teal-600 hover:underline mt-1">Import dataset</button>
                </div>
              )
              : (
                <div className="space-y-1">
                  {patients.map(p => (
                    <button
                      key={p.id}
                      onClick={() => { selectPatient(p.id); navigate(`/patients/${p.id}`); }}
                      className="w-full flex items-center gap-3 px-2 py-2 hover:bg-slate-50 rounded-lg text-left transition-colors group"
                    >
                      <div className="w-7 h-7 bg-teal-100 rounded-full flex items-center justify-center text-teal-700 text-xs font-bold flex-shrink-0">
                        {patientName(p).charAt(0).toUpperCase()}
                      </div>
                      <div className="min-w-0">
                        <p className="text-sm font-medium text-slate-700 truncate group-hover:text-teal-700">{patientName(p)}</p>
                        <p className="text-xs text-slate-400 truncate">{p.gender} · {calcAge(p.birthDate) ? `${calcAge(p.birthDate)} yrs` : '—'}</p>
                      </div>
                    </button>
                  ))}
                </div>
              )
          }
        </div>
      </div>
    </div>
  );
}
