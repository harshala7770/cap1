import { useState, useEffect } from 'react';
import { importApi } from '../services/api.js';
import { useApp } from '../context/AppContext.jsx';
import { formatDate } from '../utils/helpers.js';
import { Upload, FolderOpen, CheckCircle, XCircle, Loader2, RefreshCw, AlertTriangle, Info } from 'lucide-react';

const REQUIRED_FILES = [
  { file: 'patients.csv',     desc: 'Patient demographics (required)',         required: true },
  { file: 'encounters.csv',   desc: 'Clinical encounters/visits',              required: false },
  { file: 'conditions.csv',   desc: 'Diagnoses and conditions',                required: false },
  { file: 'medications.csv',  desc: 'Prescribed medications',                  required: false },
  { file: 'observations.csv', desc: 'Lab results and vital signs',             required: false },
  { file: 'procedures.csv',   desc: 'Medical procedures performed',            required: false },
  { file: 'allergies.csv',    desc: 'Allergies and adverse reactions',         required: false },
];

function StatusBadge({ status }) {
  const map = {
    COMPLETED: 'badge-teal',
    RUNNING:   'badge-amber',
    FAILED:    'badge-red',
    PENDING:   'badge-slate',
  };
  const upper = (status || '').toUpperCase();
  return <span className={`badge ${map[upper] || 'badge-slate'}`}>{upper || 'Unknown'}</span>;
}

export default function ImportPage() {
  const { toast } = useApp();
  const [csvDir, setCsvDir] = useState('./dataset/csv');
  const [importing, setImporting] = useState(false);
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [importResult, setImportResult] = useState(null);

  const loadJobs = async () => {
    try {
      const r = await importApi.status();
      const data = r.data?.data || r.data || [];
      setJobs(Array.isArray(data) ? data : []);
    } catch { setJobs([]); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadJobs(); }, []);

  const startImport = async () => {
    if (!csvDir.trim()) { toast('Please enter a CSV directory path', 'error'); return; }
    setImporting(true); setImportResult(null);
    try {
      const r = await importApi.start(csvDir.trim());
      const data = r.data?.data || r.data;
      setImportResult(data);
      toast('Import started successfully', 'success');
      loadJobs();
    } catch (e) {
      toast(e.message || 'Import failed to start', 'error');
    } finally { setImporting(false); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Import Dataset</h1>
        <p className="text-sm text-slate-500 mt-0.5">Import Synthea CSV files into the clinical database.</p>
      </div>

      {/* Instructions */}
      <div className="card-p space-y-4">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <Info className="h-4 w-4 text-teal-600" /> Dataset Setup Instructions
        </h2>

        <div className="bg-amber-50 border border-amber-200 rounded-lg p-3">
          <div className="flex items-start gap-2">
            <AlertTriangle className="h-4 w-4 text-amber-600 flex-shrink-0 mt-0.5" />
            <div>
              <p className="text-sm font-medium text-amber-800">Demo Dataset Available</p>
              <p className="text-xs text-amber-700 mt-0.5">
                A 10-patient synthetic demo dataset is pre-loaded at <code className="bg-amber-100 px-1 rounded">backend/dataset/csv/</code>.
                It uses Synthea-format CSV columns with clearly labeled synthetic data.
                This is NOT a real Synthea download — network was unavailable during setup.
              </p>
            </div>
          </div>
        </div>

        <div>
          <p className="text-sm font-medium text-slate-700 mb-2">Required CSV Files</p>
          <p className="text-xs text-slate-500 mb-3">Place these files in your CSV directory. Only <code>patients.csv</code> is required; all others are optional.</p>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
            {REQUIRED_FILES.map(f => (
              <div key={f.file} className="flex items-start gap-2 p-2.5 bg-slate-50 rounded-lg">
                <div className={`w-2 h-2 rounded-full mt-1.5 flex-shrink-0 ${f.required ? 'bg-teal-500' : 'bg-slate-300'}`} />
                <div>
                  <code className="text-xs font-semibold text-slate-700">{f.file}</code>
                  <p className="text-[11px] text-slate-500">{f.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-slate-50 rounded-lg p-3 text-xs text-slate-600 space-y-1">
          <p className="font-semibold">Steps after import:</p>
          <ol className="list-decimal list-inside space-y-0.5 text-slate-500">
            <li>Import completes — patients visible in Patient Directory</li>
            <li>Open each patient's detail page</li>
            <li>Click <strong>Build Evidence</strong> to index records for AI retrieval</li>
            <li>Use Clinical Assistant to ask questions</li>
          </ol>
        </div>
      </div>

      {/* Import form */}
      <div className="card-p space-y-4">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <FolderOpen className="h-4 w-4 text-teal-600" /> Start Import
        </h2>
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">CSV Directory Path</label>
          <div className="flex gap-2">
            <input
              className="input flex-1"
              value={csvDir}
              onChange={e => setCsvDir(e.target.value)}
              placeholder="./dataset/csv"
            />
            <button
              onClick={startImport}
              disabled={importing}
              className="btn btn-primary flex items-center gap-2 whitespace-nowrap"
            >
              {importing ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <Upload className="h-3.5 w-3.5" />}
              {importing ? 'Importing…' : 'Start Import'}
            </button>
          </div>
          <p className="text-xs text-slate-400 mt-1">
            Relative paths are resolved from the backend working directory. Use <code>./dataset/csv</code> for the demo dataset.
          </p>
        </div>

        {importResult && (
          <div className="bg-teal-50 border border-teal-200 rounded-lg p-3 space-y-1">
            <p className="text-sm font-medium text-teal-800 flex items-center gap-2">
              <CheckCircle className="h-4 w-4" /> Import Job Started
            </p>
            {importResult.jobId && <p className="text-xs text-teal-700">Job ID: <code>{importResult.jobId}</code></p>}
            {importResult.message && <p className="text-xs text-teal-700">{importResult.message}</p>}
          </div>
        )}
      </div>

      {/* Import history */}
      <div className="card overflow-hidden">
        <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between">
          <h2 className="text-sm font-semibold text-slate-700">Import History</h2>
          <button onClick={loadJobs} className="p-1.5 text-slate-400 hover:text-teal-600 hover:bg-teal-50 rounded transition-colors">
            <RefreshCw className="h-3.5 w-3.5" />
          </button>
        </div>
        {loading
          ? <div className="p-4 space-y-2">{[1,2,3].map(i=><div key={i} className="h-10 bg-slate-100 rounded animate-pulse"/>)}</div>
          : jobs.length === 0
            ? (
              <div className="p-8 text-center">
                <Upload className="h-8 w-8 text-slate-200 mx-auto mb-2" />
                <p className="text-sm text-slate-400">No import jobs yet.</p>
              </div>
            )
            : (
              <div className="overflow-x-auto">
                <table className="table">
                  <thead><tr>
                    <th>Job Name</th><th>Status</th>
                    <th>Imported</th><th>Skipped</th><th>Failed</th><th>Date</th>
                  </tr></thead>
                  <tbody>
                    {jobs.map((job, i) => (
                      <tr key={job.id || i}>
                        <td>
                          <p className="font-medium text-sm">{job.jobName || `Job #${job.id || i + 1}`}</p>
                          {job.csvDirectory && <p className="text-xs text-slate-400 font-mono">{job.csvDirectory}</p>}
                        </td>
                        <td><StatusBadge status={job.status} /></td>
                        <td>
                          <span className="text-green-700 font-medium">{job.importedRows ?? job.recordsImported ?? '—'}</span>
                        </td>
                        <td>
                          <span className="text-amber-600">{job.skippedRows ?? job.recordsSkipped ?? '—'}</span>
                        </td>
                        <td>
                          <span className="text-red-600">{job.failedRows ?? job.recordsFailed ?? '—'}</span>
                        </td>
                        <td className="text-xs text-slate-400">{formatDate(job.startTime || job.createdAt)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
        }
      </div>
    </div>
  );
}
