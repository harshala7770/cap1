import { useState, useRef, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { Menu, Search, Bell, Database, Zap, AlertCircle, X } from 'lucide-react';
import { patientApi } from '../../services/api.js';
import { patientName } from '../../utils/helpers.js';

const PAGE_TITLES = {
  '/':              'Overview',
  '/patients':      'Patient Directory',
  '/assistant':     'Clinical Assistant',
  '/timeline':      'Medical Timeline',
  '/lab-trends':    'Laboratory Trends',
  '/evidence':      'Evidence Explorer',
  '/contradictions':'Contradictions',
  '/documents':     'Documents',
  '/evaluation':    'Evaluation Center',
  '/import':        'Import Dataset',
  '/settings':      'Settings',
};

export default function Topbar({ onMenuClick, systemStatus }) {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [query, setQuery]           = useState('');
  const [results, setResults]       = useState([]);
  const [searching, setSearching]   = useState(false);
  const [showDropdown, setShowDropdown] = useState(false);
  const ref = useRef();

  const title = Object.entries(PAGE_TITLES).find(([k]) =>
    pathname === k || (k !== '/' && pathname.startsWith(k))
  )?.[1] || 'Clinical Evidence AI';

  // Global patient search
  useEffect(() => {
    if (!query.trim()) { setResults([]); setShowDropdown(false); return; }
    const timer = setTimeout(async () => {
      setSearching(true);
      try {
        const res = await patientApi.list(0, 6, query);
        setResults(res.data.data?.content || []);
        setShowDropdown(true);
      } catch { /* ignore */ }
      finally { setSearching(false); }
    }, 300);
    return () => clearTimeout(timer);
  }, [query]);

  useEffect(() => {
    const handler = e => { if (ref.current && !ref.current.contains(e.target)) setShowDropdown(false); };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const aiOk  = systemStatus?.ai?.configured;
  const dbOk  = systemStatus?.database?.connected;
  const dataMode = systemStatus?.dataset?.dataMode || 'EMPTY';

  return (
    <header className="h-16 bg-white border-b border-slate-200 flex items-center px-4 gap-4 z-20">
      {/* Menu button */}
      <button onClick={onMenuClick} className="lg:hidden p-2 rounded-lg hover:bg-slate-100 text-slate-600">
        <Menu className="h-5 w-5" />
      </button>

      {/* Title */}
      <h1 className="font-semibold text-slate-800 text-sm hidden sm:block min-w-[120px]">{title}</h1>

      {/* Global search */}
      <div ref={ref} className="relative flex-1 max-w-md">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
        <input
          type="text"
          value={query}
          onChange={e => setQuery(e.target.value)}
          placeholder="Search patients…"
          className="w-full pl-9 pr-8 py-2 text-sm border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-teal-500 bg-slate-50"
        />
        {query && (
          <button onClick={() => { setQuery(''); setShowDropdown(false); }} className="absolute right-2 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600">
            <X className="h-3.5 w-3.5" />
          </button>
        )}
        {showDropdown && (
          <div className="absolute top-full mt-1 w-full bg-white border border-slate-200 rounded-xl shadow-elevated z-50 overflow-hidden">
            {searching && <p className="text-xs text-slate-500 px-4 py-3">Searching…</p>}
            {!searching && results.length === 0 && <p className="text-xs text-slate-500 px-4 py-3">No patients found</p>}
            {results.map(p => (
              <button key={p.id} onClick={() => { navigate(`/patients/${p.id}`); setQuery(''); setShowDropdown(false); }}
                className="w-full text-left px-4 py-2.5 hover:bg-teal-50 text-sm flex items-center gap-3 border-b border-slate-50 last:border-0">
                <div className="w-7 h-7 rounded-full bg-teal-100 flex items-center justify-center text-xs font-bold text-teal-700 flex-shrink-0">
                  {patientName(p).charAt(0)}
                </div>
                <div>
                  <p className="font-medium text-slate-800">{patientName(p)}</p>
                  <p className="text-[11px] text-slate-400">{p.syntheaId}</p>
                </div>
              </button>
            ))}
          </div>
        )}
      </div>

      <div className="ml-auto flex items-center gap-2">
        {/* Status indicators */}
        <div className="hidden md:flex items-center gap-1.5 text-xs">
          <span className={`flex items-center gap-1 px-2 py-1 rounded-full border text-xs font-medium ${dbOk ? 'bg-green-50 text-green-700 border-green-200' : 'bg-red-50 text-red-700 border-red-200'}`}>
            <span className={`w-1.5 h-1.5 rounded-full ${dbOk ? 'bg-green-500' : 'bg-red-500'}`} />
            DB
          </span>
          <span className={`flex items-center gap-1 px-2 py-1 rounded-full border text-xs font-medium ${aiOk ? 'bg-teal-50 text-teal-700 border-teal-200' : 'bg-slate-100 text-slate-500 border-slate-200'}`}>
            <Zap className="h-3 w-3" />
            {aiOk ? 'AI Active' : 'AI Off'}
          </span>
          {dataMode !== 'EMPTY' && (
            <span className={`flex items-center gap-1 px-2 py-1 rounded-full border text-xs font-medium ${dataMode === 'SYNTHEA' ? 'bg-blue-50 text-blue-700 border-blue-200' : 'bg-amber-50 text-amber-700 border-amber-200'}`}>
              <Database className="h-3 w-3" />
              {dataMode}
            </span>
          )}
        </div>
      </div>
    </header>
  );
}
