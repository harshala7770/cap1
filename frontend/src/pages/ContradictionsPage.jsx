import { useState, useEffect } from 'react';
import { patientApi } from '../services/api.js';
import { patientName, formatDate } from '../utils/helpers.js';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import { AlertTriangle, RefreshCw, Loader2, CheckCircle } from 'lucide-react';

export default function ContradictionsPage() {
  const [patientId, setPatientId] = useState(null);
  const [patient, setPatient] = useState(null);
  const [contradictions, setContradictions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [detecting, setDetecting] = useState(false);

  useEffect(() => {
    if (!patientId) { setContradictions([]); return; }
    setLoading(true);
    Promise.all([
      patientApi.contradictions(patientId),
      patientApi.overview(patientId),
    ]).then(([cRes, oRes]) => {
      const data = cRes.data?.data || cRes.data || [];
      setContradictions(Array.isArray(data) ? data : []);
      setPatient(oRes.data?.data?.patient || oRes.data?.data || oRes.data);
    }).catch(() => setContradictions([])).finally(() => setLoading(false));
  }, [patientId]);

  const detect = async () => {
    if (!patientId) return;
    setDetecting(true);
    try {
      await patientApi.detectContradictions(patientId);
      const r = await patientApi.contradictions(patientId);
      const data = r.data?.data || r.data || [];
      setContradictions(Array.isArray(data) ? data : []);
    } catch {}
    finally { setDetecting(false); }
  };

  const sevColor = {
    HIGH:   'bg-red-50 border-red-200 text-red-700',
    MEDIUM: 'bg-amber-50 border-amber-200 text-amber-700',
    LOW:    'bg-blue-50 border-blue-200 text-blue-700',
  };

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Contradictions</h1>
        <p className="text-sm text-slate-500 mt-0.5">Detect conflicting or inconsistent information across a patient's records.</p>
      </div>

      <div className="flex flex-wrap items-end gap-3">
        <div className="max-w-sm flex-1">
          <PatientSelector value={patientId} onChange={setPatientId} />
        </div>
        <button
          onClick={detect}
          disabled={!patientId || detecting}
          className="btn btn-primary flex items-center gap-2 text-sm"
        >
          {detecting ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <RefreshCw className="h-3.5 w-3.5" />}
          {detecting ? 'Detecting…' : 'Detect Contradictions'}
        </button>
      </div>

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2 flex items-center justify-between flex-wrap gap-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
          <span className="text-xs text-teal-600">{contradictions.length} issue{contradictions.length !== 1 ? 's' : ''} found</span>
        </div>
      )}

      {loading && <div className="space-y-3">{[1,2,3].map(i=><div key={i} className="h-24 bg-slate-100 rounded-lg animate-pulse"/>)}</div>}
      {!loading && !patientId && <EmptyState icon={AlertTriangle} title="No patient selected" description="Choose a patient, then click Detect Contradictions." />}
      {!loading && patientId && contradictions.length === 0 && (
        <div className="card-p text-center py-10">
          <CheckCircle className="h-10 w-10 text-green-400 mx-auto mb-3" />
          <p className="text-sm font-medium text-slate-700">No contradictions detected</p>
          <p className="text-xs text-slate-400 mt-1">Records appear consistent or detection hasn't been run yet.</p>
          <button onClick={detect} disabled={detecting} className="btn btn-primary text-sm mt-4 flex items-center gap-2 mx-auto">
            <RefreshCw className="h-3.5 w-3.5" /> Run Detection
          </button>
        </div>
      )}

      {!loading && contradictions.length > 0 && (
        <div className="space-y-3">
          {contradictions.map((c, i) => {
            const cls = sevColor[c.severity] || sevColor.LOW;
            return (
              <div key={c.id || i} className={`card-p border ${cls} space-y-2`}>
                <div className="flex items-start justify-between gap-2 flex-wrap">
                  <div className="flex items-center gap-2">
                    <AlertTriangle className="h-4 w-4 flex-shrink-0" />
                    <span className="text-sm font-semibold capitalize">
                      {c.category || c.contradictionType || 'Possible Conflict'}
                    </span>
                  </div>
                  <div className="flex items-center gap-2 flex-wrap">
                    {c.severity && <span className="badge badge-amber">{c.severity}</span>}
                    <span className="badge badge-slate">Needs Review</span>
                    <span className="text-xs opacity-60">{formatDate(c.detectedDate || c.createdAt)}</span>
                  </div>
                </div>
                <p className="text-sm">{c.description || c.details}</p>
                {(c.evidence1Text || c.evidence2Text) && (
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 border-t border-current/10">
                    {c.evidence1Text && (
                      <div className="bg-white/50 rounded p-2">
                        <p className="text-[10px] font-semibold uppercase mb-1 opacity-70">Record A</p>
                        <p className="text-xs">{c.evidence1Text}</p>
                        {c.evidence1Date && <p className="text-[10px] opacity-60 mt-1">{formatDate(c.evidence1Date)}</p>}
                      </div>
                    )}
                    {c.evidence2Text && (
                      <div className="bg-white/50 rounded p-2">
                        <p className="text-[10px] font-semibold uppercase mb-1 opacity-70">Record B</p>
                        <p className="text-xs">{c.evidence2Text}</p>
                        {c.evidence2Date && <p className="text-[10px] opacity-60 mt-1">{formatDate(c.evidence2Date)}</p>}
                      </div>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
