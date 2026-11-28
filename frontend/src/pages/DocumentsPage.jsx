import { useState, useEffect, useRef } from 'react';
import { patientApi } from '../services/api.js';
import { patientName, formatDate } from '../utils/helpers.js';
import { useApp } from '../context/AppContext.jsx';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import { FileText, Upload, CloudUpload, CheckCircle, XCircle, Loader2, Eye } from 'lucide-react';

function StatusBadge({ status }) {
  const map = {
    UPLOADED:   'badge-slate',
    PROCESSING: 'badge-amber',
    PROCESSED:  'badge-teal',
    FAILED:     'badge-red',
  };
  return <span className={`badge ${map[status] || 'badge-slate'}`}>{status || 'Unknown'}</span>;
}

export default function DocumentsPage() {
  const { toast } = useApp();
  const fileRef = useRef(null);
  const [patientId, setPatientId] = useState(null);
  const [patient, setPatient] = useState(null);
  const [docs, setDocs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [dragOver, setDragOver] = useState(false);

  const loadDocs = async (pid) => {
    if (!pid) { setDocs([]); return; }
    setLoading(true);
    try {
      const r = await patientApi.documents(pid);
      const data = r.data?.data || r.data || [];
      setDocs(Array.isArray(data) ? data : []);
    } catch { setDocs([]); }
    finally { setLoading(false); }
  };

  useEffect(() => {
    if (!patientId) { setDocs([]); setPatient(null); return; }
    loadDocs(patientId);
    patientApi.overview(patientId)
      .then(r => setPatient(r.data?.data?.patient || r.data?.data || r.data))
      .catch(() => setPatient(null));
  }, [patientId]);

  const upload = async (file) => {
    if (!patientId || !file) return;
    if (!file.name.endsWith('.pdf')) { toast('Only PDF files are supported', 'error'); return; }
    setUploading(true);
    try {
      const form = new FormData();
      form.append('file', file);
      await patientApi.uploadDocument(patientId, form);
      toast('Document uploaded successfully', 'success');
      loadDocs(patientId);
    } catch (e) {
      toast(e.message || 'Upload failed', 'error');
    } finally { setUploading(false); }
  };

  const handleDrop = (e) => {
    e.preventDefault(); setDragOver(false);
    const file = e.dataTransfer.files[0];
    if (file) upload(file);
  };

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Documents</h1>
        <p className="text-sm text-slate-500 mt-0.5">Upload and process clinical PDF documents for a patient.</p>
      </div>

      <div className="max-w-sm">
        <PatientSelector value={patientId} onChange={setPatientId} />
      </div>

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
        </div>
      )}

      {/* Upload area */}
      <div
        onDragOver={e => { e.preventDefault(); setDragOver(true); }}
        onDragLeave={() => setDragOver(false)}
        onDrop={handleDrop}
        className={`card-p border-2 border-dashed transition-colors text-center cursor-pointer ${
          dragOver ? 'border-teal-400 bg-teal-50' : 'border-slate-200 hover:border-teal-300'
        } ${!patientId ? 'opacity-40 cursor-not-allowed' : ''}`}
        onClick={() => patientId && fileRef.current?.click()}
      >
        <input ref={fileRef} type="file" accept=".pdf" className="hidden" onChange={e => upload(e.target.files[0])} />
        {uploading
          ? <Loader2 className="h-8 w-8 text-teal-500 mx-auto mb-2 animate-spin" />
          : <CloudUpload className="h-8 w-8 text-slate-300 mx-auto mb-2" />
        }
        <p className="text-sm font-medium text-slate-600">{uploading ? 'Uploading…' : 'Drop a PDF here or click to browse'}</p>
        <p className="text-xs text-slate-400 mt-1">Only PDF files · {patientId ? 'Ready to upload' : 'Select a patient first'}</p>
      </div>

      {/* Documents list */}
      {loading && <div className="space-y-2">{[1,2,3].map(i=><div key={i} className="h-12 bg-slate-100 rounded animate-pulse"/>)}</div>}
      {!loading && !patientId && <EmptyState icon={FileText} title="No patient selected" description="Choose a patient to view their documents." />}
      {!loading && patientId && docs.length === 0 && (
        <EmptyState icon={Upload} title="No documents uploaded" description="Upload a PDF clinical document to extract and analyze it." />
      )}

      {!loading && docs.length > 0 && (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="table">
              <thead><tr><th>Filename</th><th>Uploaded</th><th>Status</th><th>Pages</th><th className="text-right">Action</th></tr></thead>
              <tbody>
                {docs.map((doc, i) => (
                  <tr key={doc.id || i}>
                    <td>
                      <div className="flex items-center gap-2">
                        <FileText className="h-4 w-4 text-amber-500 flex-shrink-0" />
                        <span className="font-medium text-sm">{doc.fileName || doc.originalFilename}</span>
                      </div>
                    </td>
                    <td className="text-sm">{formatDate(doc.uploadedAt || doc.createdAt)}</td>
                    <td><StatusBadge status={doc.processingStatus || doc.status} /></td>
                    <td className="text-sm text-slate-500">{doc.pageCount ?? '—'}</td>
                    <td className="text-right">
                      {doc.extractedText && (
                        <button
                          onClick={() => alert(doc.extractedText?.slice(0, 500) + '…')}
                          className="p-1.5 text-slate-400 hover:text-teal-600 hover:bg-teal-50 rounded transition-colors"
                          title="Preview text"
                        >
                          <Eye className="h-3.5 w-3.5" />
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
