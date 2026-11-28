import { useState, useEffect } from 'react';
import { evalApi } from '../services/api.js';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import { patientName, formatDate, formatNum } from '../utils/helpers.js';
import { patientApi } from '../services/api.js';
import { BarChart2, Loader2, RefreshCw, CheckCircle, AlertTriangle, XCircle } from 'lucide-react';

function ScoreBadge({ score }) {
  if (score == null) return <span className="text-slate-400">—</span>;
  const pct = Math.round(score * 100);
  const color = pct >= 70 ? 'text-green-700 bg-green-50' : pct >= 40 ? 'text-amber-700 bg-amber-50' : 'text-red-700 bg-red-50';
  return <span className={`inline-block px-2 py-0.5 rounded text-xs font-semibold ${color}`}>{pct}%</span>;
}

export default function EvaluationPage() {
  const [patientId, setPatientId] = useState(null);
  const [patient, setPatient] = useState(null);
  const [running, setRunning] = useState(false);
  const [results, setResults] = useState(null);
  const [history, setHistory] = useState([]);
  const [histLoading, setHistLoading] = useState(false);

  useEffect(() => {
    setHistLoading(true);
    evalApi.allResults()
      .then(r => {
        const data = r.data?.data || r.data || [];
        setHistory(Array.isArray(data) ? data : []);
      })
      .catch(() => setHistory([]))
      .finally(() => setHistLoading(false));
  }, []);

  useEffect(() => {
    if (!patientId) { setPatient(null); return; }
    patientApi.overview(patientId)
      .then(r => setPatient(r.data?.data?.patient || r.data?.data || r.data))
      .catch(() => setPatient(null));
  }, [patientId]);

  const run = async () => {
    if (!patientId) return;
    setRunning(true); setResults(null);
    try {
      const r = await evalApi.run(patientId);
      setResults(r.data?.data || r.data);
      // refresh history
      const h = await evalApi.allResults();
      const data = h.data?.data || h.data || [];
      setHistory(Array.isArray(data) ? data : []);
    } catch (e) {
      setResults({ error: e.message });
    } finally { setRunning(false); }
  };

  const metricCards = results && !results.error ? [
    { label: 'Avg Relevance',       value: results.avgRelevanceScore,       icon: CheckCircle, color: 'text-blue-600 bg-blue-50' },
    { label: 'Factual Accuracy',    value: results.avgFactualAccuracyScore, icon: CheckCircle, color: 'text-green-600 bg-green-50' },
    { label: 'Citation Score',      value: results.avgCitationScore,        icon: CheckCircle, color: 'text-teal-600 bg-teal-50' },
    { label: 'Questions Evaluated', value: results.totalQuestions ?? results.questionResults?.length, icon: BarChart2, color: 'text-purple-600 bg-purple-50', raw: true },
  ] : [];

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Evaluation Center</h1>
        <p className="text-sm text-slate-500 mt-0.5">Measure retrieval quality, citation accuracy, and evidence relevance.</p>
      </div>

      <div className="flex flex-wrap items-end gap-3">
        <div className="max-w-sm flex-1">
          <PatientSelector value={patientId} onChange={setPatientId} />
        </div>
        <button
          onClick={run}
          disabled={!patientId || running}
          className="btn btn-primary flex items-center gap-2 text-sm"
        >
          {running ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <RefreshCw className="h-3.5 w-3.5" />}
          {running ? 'Running…' : 'Run Evaluation'}
        </button>
      </div>

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
        </div>
      )}

      {running && (
        <div className="card-p text-center py-10">
          <Loader2 className="h-10 w-10 text-teal-500 mx-auto mb-3 animate-spin" />
          <p className="text-sm text-slate-600">Running evaluation suite…</p>
          <p className="text-xs text-slate-400 mt-1">This may take a moment depending on the number of records.</p>
        </div>
      )}

      {results?.error && (
        <div className="card-p border-l-4 border-red-400 bg-red-50">
          <div className="flex items-center gap-2">
            <XCircle className="h-4 w-4 text-red-600" />
            <p className="text-sm text-red-700">{results.error}</p>
          </div>
        </div>
      )}

      {results && !results.error && !running && (
        <>
          {/* Metric cards */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {metricCards.map(m => (
              <div key={m.label} className="card-p">
                <div className={`w-8 h-8 rounded-lg flex items-center justify-center mb-2 ${m.color}`}>
                  <m.icon className="h-4 w-4" />
                </div>
                <p className="text-xs text-slate-500 mb-1">{m.label}</p>
                {m.raw
                  ? <p className="text-2xl font-bold text-slate-800">{m.value ?? '—'}</p>
                  : <div className="text-2xl font-bold text-slate-800">
                      {m.value != null ? `${Math.round(m.value * 100)}%` : '—'}
                    </div>
                }
              </div>
            ))}
          </div>

          {/* Results table */}
          {results.questionResults?.length > 0 && (
            <div className="card overflow-hidden">
              <div className="px-4 py-3 border-b border-slate-200">
                <h3 className="text-sm font-semibold text-slate-700">Question-Level Results</h3>
              </div>
              <div className="overflow-x-auto">
                <table className="table">
                  <thead><tr>
                    <th>Question</th>
                    <th>Evidence</th>
                    <th>Conflict</th>
                    <th>Insufficient</th>
                    <th>Relevance</th>
                    <th>Accuracy</th>
                    <th>Citation</th>
                  </tr></thead>
                  <tbody>
                    {results.questionResults.map((q, i) => (
                      <tr key={i}>
                        <td className="max-w-xs">
                          <p className="text-sm line-clamp-2">{q.question}</p>
                        </td>
                        <td className="text-sm">{q.evidenceCount ?? '—'}</td>
                        <td>{q.hasConflict
                          ? <span className="badge badge-red">Yes</span>
                          : <span className="badge badge-teal">No</span>}
                        </td>
                        <td>{q.insufficientEvidence
                          ? <span className="badge badge-amber">Yes</span>
                          : <span className="badge badge-teal">No</span>}
                        </td>
                        <td><ScoreBadge score={q.relevanceScore} /></td>
                        <td><ScoreBadge score={q.factualAccuracyScore} /></td>
                        <td><ScoreBadge score={q.citationScore} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}

      {/* History */}
      <div className="card overflow-hidden">
        <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
            <BarChart2 className="h-4 w-4 text-teal-600" /> Evaluation History
          </h3>
        </div>
        {histLoading
          ? <div className="p-4 space-y-2">{[1,2,3].map(i=><div key={i} className="h-10 bg-slate-100 rounded animate-pulse"/>)}</div>
          : history.length === 0
            ? (
              <div className="p-8 text-center">
                <EmptyState
                  icon={BarChart2}
                  title="No evaluations yet"
                  description="Run your first evaluation to measure retrieval quality."
                />
              </div>
            )
            : (
              <div className="overflow-x-auto">
                <table className="table">
                  <thead><tr>
                    <th>Run ID</th><th>Patient</th><th>Questions</th>
                    <th>Relevance</th><th>Accuracy</th><th>Citation</th><th>Date</th>
                  </tr></thead>
                  <tbody>
                    {history.map((h, i) => (
                      <tr key={h.id || h.runId || i}>
                        <td className="text-xs font-mono text-slate-400">{(h.runId || h.id || '').toString().slice(0, 8)}</td>
                        <td className="text-sm">{h.patientName || h.patientId || '—'}</td>
                        <td className="text-sm">{h.totalQuestions ?? '—'}</td>
                        <td><ScoreBadge score={h.avgRelevanceScore} /></td>
                        <td><ScoreBadge score={h.avgFactualAccuracyScore} /></td>
                        <td><ScoreBadge score={h.avgCitationScore} /></td>
                        <td className="text-xs text-slate-400">{formatDate(h.createdAt || h.runDate)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
        }
      </div>

      {!patientId && !results && !running && history.length === 0 && (
        <div className="card-p text-center py-6 text-sm text-slate-400">
          Select a patient above and click <strong>Run Evaluation</strong> to begin.
        </div>
      )}
    </div>
  );
}
