import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import { patientName, calcAge, formatDate } from '../utils/helpers.js';
import { useApp } from '../context/AppContext.jsx';
import { SkeletonTable } from '../components/ui/Skeleton.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import ErrorState from '../components/ui/ErrorState.jsx';
import Pagination from '../components/ui/Pagination.jsx';
import { Users, Search, MessageSquare, ChevronRight, Upload } from 'lucide-react';

export default function PatientsPage() {
  const navigate = useNavigate();
  const { selectPatient } = useApp();
  const [patients, setPatients] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');

  useEffect(() => {
    const t = setTimeout(() => setDebouncedSearch(search), 300);
    return () => clearTimeout(t);
  }, [search]);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const r = await patientApi.list(page, 20, debouncedSearch);
      const data = r.data?.data;
      if (data?.content) {
        setPatients(data.content);
        setTotal(data.totalElements || data.content.length);
      } else if (Array.isArray(data)) {
        setPatients(data);
        setTotal(data.length);
      } else {
        setPatients([]);
        setTotal(0);
      }
    } catch (err) {
      setPatients([]);
      setTotal(0);
      setError(err);
    }
    finally { setLoading(false); }
  }, [page, debouncedSearch]);

  useEffect(() => { load(); }, [load]);
  useEffect(() => { setPage(0); }, [debouncedSearch]);

  const isDemo = (p) => p.syntheaId?.startsWith('DEMO');

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-xl font-bold text-slate-800">Patient Directory</h1>
          <p className="text-sm text-slate-500 mt-0.5">Search and explore synthetic patient records.</p>
        </div>
        <button onClick={() => navigate('/import')} className="btn btn-secondary flex items-center gap-2 text-sm">
          <Upload className="h-4 w-4" /> Import Dataset
        </button>
      </div>

      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
        <input
          className="input pl-9 w-full"
          placeholder="Search by name, ID, city…"
          value={search}
          onChange={e => setSearch(e.target.value)}
        />
      </div>

      <div className="card overflow-hidden">
        {loading
          ? <SkeletonTable rows={8} cols={6} />
          : error
            ? <div className="p-6"><ErrorState error={error} onRetry={load} title="Could not load patients" /></div>
          : patients.length === 0
            ? (
              <div className="p-10">
                <EmptyState
                  icon={Users}
                  title={debouncedSearch ? 'No matching patients' : 'No patients yet'}
                  description={debouncedSearch ? 'Try a different search term.' : 'Import a dataset to get started.'}
                  action={!debouncedSearch ? { label: 'Import Dataset', onClick: () => navigate('/import') } : undefined}
                />
              </div>
            )
            : (
              <div className="overflow-x-auto">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Patient</th>
                      <th>Synthea ID</th>
                      <th>Gender</th>
                      <th>Age</th>
                      <th>Location</th>
                      <th className="text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {patients.map(p => (
                      <tr
                        key={p.id}
                        className="cursor-pointer hover:bg-slate-50 transition-colors"
                        onClick={() => { selectPatient(p.id); navigate(`/patients/${p.id}`); }}
                      >
                        <td>
                          <div className="flex items-center gap-3">
                            <div className="w-8 h-8 bg-teal-100 rounded-full flex items-center justify-center text-teal-700 text-xs font-bold flex-shrink-0">
                              {patientName(p).charAt(0).toUpperCase()}
                            </div>
                            <div>
                              <p className="font-medium text-slate-800">{patientName(p)}</p>
                              {p.race && <p className="text-xs text-slate-400">{p.race}</p>}
                            </div>
                          </div>
                        </td>
                        <td>
                          <div className="flex items-center gap-2">
                            <span className="text-xs text-slate-400 font-mono">{(p.syntheaId || '').slice(0, 10)}…</span>
                            {isDemo(p) && <span className="badge badge-amber text-[10px]">DEMO</span>}
                          </div>
                        </td>
                        <td><span className="capitalize text-sm">{p.gender || '—'}</span></td>
                        <td><span className="text-sm">{calcAge(p.birthDate) ?? '—'}</span></td>
                        <td><span className="text-sm text-slate-600">{p.city ? `${p.city}, ${p.state || ''}` : '—'}</span></td>
                        <td className="text-right">
                          <div className="flex items-center justify-end gap-1" onClick={e => e.stopPropagation()}>
                            <button
                              onClick={() => navigate(`/assistant/${p.id}`)}
                              className="p-1.5 text-slate-400 hover:text-teal-600 hover:bg-teal-50 rounded transition-colors"
                              title="Ask AI"
                            >
                              <MessageSquare className="h-3.5 w-3.5" />
                            </button>
                            <button
                              onClick={() => { selectPatient(p.id); navigate(`/patients/${p.id}`); }}
                              className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded transition-colors"
                              title="View"
                            >
                              <ChevronRight className="h-3.5 w-3.5" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
        }
      </div>

      {!loading && total > 20 && (
        <Pagination page={page} totalPages={Math.ceil(total / 20)} onChange={setPage} />
      )}
    </div>
  );
}
