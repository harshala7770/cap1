import { useState, useEffect } from 'react';
import { patientApi } from '../services/api.js';
import { patientName, formatDate, getRecordColor } from '../utils/helpers.js';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EvidenceModal from '../components/ui/EvidenceModal.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import { Search, Layers, Eye } from 'lucide-react';

const TYPES = ['ALL', 'CONDITION', 'MEDICATION', 'OBSERVATION', 'ALLERGY', 'PROCEDURE', 'ENCOUNTER'];

export default function EvidencePage() {
  const [patientId, setPatientId] = useState(null);
  const [patient, setPatient] = useState(null);
  const [chunks, setChunks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [filter, setFilter] = useState('ALL');
  const [selected, setSelected] = useState(null);

  useEffect(() => {
    if (!patientId) { setChunks([]); return; }
    setLoading(true);
    Promise.all([
      patientApi.history(patientId),
      patientApi.overview(patientId),
    ]).then(([hRes, oRes]) => {
      const data = hRes.data?.data || hRes.data || [];
      setChunks(Array.isArray(data) ? data : []);
      setPatient(oRes.data?.data?.patient || oRes.data?.data || oRes.data);
    }).catch(() => setChunks([])).finally(() => setLoading(false));
  }, [patientId]);

  const filtered = filter === 'ALL' ? chunks : chunks.filter(c => c.recordType === filter);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Evidence Explorer</h1>
        <p className="text-sm text-slate-500 mt-0.5">Browse evidence chunks extracted from patient records.</p>
      </div>

      <div className="max-w-sm">
        <PatientSelector value={patientId} onChange={setPatientId} />
      </div>

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2 flex items-center justify-between flex-wrap gap-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
          <span className="text-xs text-teal-600">{chunks.length} evidence chunk{chunks.length !== 1 ? 's' : ''}</span>
        </div>
      )}

      {chunks.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {TYPES.map(t => (
            <button
              key={t}
              onClick={() => setFilter(t)}
              className={`px-3 py-1 text-xs font-medium rounded-full border transition-colors ${
                filter === t
                  ? 'bg-teal-600 text-white border-teal-600'
                  : 'bg-white text-slate-600 border-slate-200 hover:border-slate-300'
              }`}
            >
              {t}
              {t !== 'ALL' && <span className="ml-1 opacity-60">{chunks.filter(c => c.recordType === t).length}</span>}
            </button>
          ))}
        </div>
      )}

      {loading && <div className="space-y-2">{[1,2,3,4,5].map(i=><div key={i} className="h-14 bg-slate-100 rounded animate-pulse"/>)}</div>}
      {!loading && !patientId && <EmptyState icon={Search} title="No patient selected" description="Choose a patient to explore evidence." />}
      {!loading && patientId && chunks.length === 0 && (
        <EmptyState icon={Layers} title="No evidence chunks" description="Use Build Evidence on the patient page to generate evidence from records." />
      )}

      {!loading && filtered.length > 0 && (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="table">
              <thead><tr><th>#</th><th>Type</th><th>Date</th><th>Source</th><th>Content</th><th className="text-right">Action</th></tr></thead>
              <tbody>
                {filtered.map((chunk, i) => {
                  const col = getRecordColor(chunk.recordType);
                  return (
                    <tr key={chunk.id || i} className="hover:bg-slate-50">
                      <td className="text-xs text-slate-400 font-mono">{chunk.id || i + 1}</td>
                      <td><span className={`badge text-[10px] ${col.bg} ${col.text} border ${col.border}`}>{chunk.recordType}</span></td>
                      <td className="text-xs">{formatDate(chunk.recordDate)}</td>
                      <td className="text-xs text-slate-400 font-mono max-w-[80px] truncate">{chunk.sourceRecordId || '—'}</td>
                      <td className="max-w-sm">
                        <p className="text-xs text-slate-600 line-clamp-2">{chunk.chunkText}</p>
                        {chunk.clinicalValue && <p className="text-xs text-teal-700 font-medium mt-0.5">Value: {chunk.clinicalValue}</p>}
                      </td>
                      <td className="text-right">
                        <button
                          onClick={() => setSelected(chunk)}
                          className="p-1.5 text-slate-400 hover:text-teal-600 hover:bg-teal-50 rounded transition-colors"
                          title="View"
                        >
                          <Eye className="h-3.5 w-3.5" />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {selected && <EvidenceModal chunk={selected} onClose={() => setSelected(null)} />}
    </div>
  );
}
