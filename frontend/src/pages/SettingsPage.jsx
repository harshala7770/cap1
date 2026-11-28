import { useState, useEffect } from 'react';
import { healthApi } from '../services/api.js';
import { CheckCircle, XCircle, ExternalLink, Database, Cpu, Server, Info } from 'lucide-react';

function StatusRow({ label, ok, detail }) {
  return (
    <div className="flex items-center justify-between py-2.5 border-b border-slate-100 last:border-0">
      <div>
        <p className="text-sm font-medium text-slate-700">{label}</p>
        {detail && <p className="text-xs text-slate-400">{detail}</p>}
      </div>
      {ok
        ? <span className="flex items-center gap-1.5 text-green-600 text-sm font-medium"><CheckCircle className="h-4 w-4" /> Connected</span>
        : <span className="flex items-center gap-1.5 text-red-500 text-sm font-medium"><XCircle className="h-4 w-4" /> Unavailable</span>
      }
    </div>
  );
}

function InfoRow({ label, value, mono }) {
  return (
    <div className="flex items-center justify-between py-2 border-b border-slate-100 last:border-0">
      <span className="text-sm text-slate-500">{label}</span>
      <span className={`text-sm font-medium text-slate-700 ${mono ? 'font-mono' : ''}`}>{value || '—'}</span>
    </div>
  );
}

const TECH_STACK = [
  { layer: 'Frontend',   tech: 'React 19 · Vite · Tailwind CSS v3 · Recharts · Lucide' },
  { layer: 'Backend',    tech: 'Java 17 · Spring Boot 3.3 · Maven · Spring Data JPA' },
  { layer: 'Database',   tech: 'MySQL 8 · Hibernate ORM' },
  { layer: 'AI',         tech: 'Google Gemini API (direct REST) · RAG pipeline' },
  { layer: 'Vector',     tech: 'Keyword-based retrieval (ChromaDB optional)' },
  { layer: 'Dataset',    tech: 'Synthea synthetic CSV (10-patient demo)' },
  { layer: 'Documents',  tech: 'Apache PDFBox 3.x' },
  { layer: 'API Docs',   tech: 'SpringDoc OpenAPI / Swagger UI' },
];

export default function SettingsPage() {
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    healthApi.status()
      .then(r => setStatus(r.data?.data || r.data))
      .catch(() => setStatus(null))
      .finally(() => setLoading(false));
  }, []);

  const db = status?.database || {};
  const ai = status?.ai || {};
  const ds = status?.dataset || {};

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Settings</h1>
        <p className="text-sm text-slate-500 mt-0.5">Application configuration, system status, and integration details.</p>
      </div>

      {/* App info */}
      <div className="card-p space-y-3">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <Info className="h-4 w-4 text-teal-600" /> Application Info
        </h2>
        <InfoRow label="Application Name" value="Clinical Evidence AI" />
        <InfoRow label="Version" value="1.0.0-prototype" />
        <InfoRow label="Dataset" value={`Synthetic Demo — ${ds.patientCount ?? '?'} patients (${ds.dataMode || 'Demo'})`} />
        <InfoRow label="Environment" value="Research / Educational Prototype" />
        <div className="pt-2 border-t border-slate-100">
          <p className="text-xs text-slate-500 italic">
            ⚠️ This system uses synthetic patient data only. It is not a clinical diagnosis tool and must not replace healthcare professionals.
          </p>
        </div>
      </div>

      {/* System status */}
      <div className="card-p space-y-2">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <Server className="h-4 w-4 text-teal-600" /> System Status
        </h2>
        {loading
          ? <div className="space-y-2">{[1,2,3].map(i=><div key={i} className="h-10 bg-slate-100 rounded animate-pulse"/>)}</div>
          : (
            <>
              <StatusRow label="MySQL Database" ok={db.connected} detail={`${db.patientCount ?? 0} patients, ${db.observationCount ?? 0} observations`} />
              <StatusRow label="Backend API"    ok={true}        detail="Spring Boot · /api" />
              <StatusRow label="AI (Gemini)"    ok={ai.configured} detail={ai.configured ? `Model: ${ai.modelName || 'gemini-flash'}` : 'Set AI_ENABLED=true + GEMINI_API_KEY'} />
              <StatusRow label="Vector Store"   ok={ai.retrieval !== 'none'} detail={`Mode: ${ai.retrieval || 'keyword'}`} />
            </>
          )
        }
      </div>

      {/* AI Configuration */}
      <div className="card-p space-y-3">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <Cpu className="h-4 w-4 text-teal-600" /> AI Configuration
        </h2>
        <InfoRow label="AI Enabled" value={ai.enabled ? '✅ Enabled' : '❌ Disabled'} />
        <InfoRow label="API Key" value={ai.configured ? '✅ Configured' : '❌ Not configured'} />
        <InfoRow label="Mode" value={ai.mode || (ai.enabled ? 'Gemini LLM' : 'Evidence Retrieval')} />
        <InfoRow label="Model" value={ai.modelName || (ai.configured ? 'gemini-2.0-flash' : '—')} />
        <InfoRow label="Retrieval" value={ai.retrieval || 'keyword'} />

        <div className="bg-slate-50 rounded-lg p-3 text-xs text-slate-600 space-y-2 mt-2">
          <p className="font-semibold">Enable Gemini AI:</p>
          <p>Add to <code className="bg-slate-200 px-1 rounded">backend/.env</code> or set as environment variables:</p>
          <pre className="bg-slate-900 text-green-400 rounded p-2 text-[11px] overflow-x-auto">{`AI_ENABLED=true\nGEMINI_API_KEY=your_key_here\nGEMINI_MODEL=gemini-2.0-flash`}</pre>
          <p className="text-slate-500">Never commit your API key to version control.</p>
        </div>
      </div>

      {/* Tech stack */}
      <div className="card-p space-y-3">
        <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
          <Database className="h-4 w-4 text-teal-600" /> Technology Stack
        </h2>
        <div className="space-y-0">
          {TECH_STACK.map(t => (
            <div key={t.layer} className="flex items-baseline justify-between py-2 border-b border-slate-100 last:border-0">
              <span className="text-xs font-semibold text-slate-500 uppercase tracking-wide w-24 flex-shrink-0">{t.layer}</span>
              <span className="text-sm text-slate-700 flex-1">{t.tech}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Links */}
      <div className="card-p space-y-3">
        <h2 className="text-sm font-semibold text-slate-700">Developer Links</h2>
        <div className="space-y-2">
          {[
            { label: 'Swagger / OpenAPI Docs', url: 'http://localhost:8080/swagger-ui.html' },
            { label: 'API Base URL',           url: 'http://localhost:8080/api' },
            { label: 'Health Status',          url: 'http://localhost:8080/api/health/status' },
          ].map(l => (
            <a
              key={l.url}
              href={l.url}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center justify-between p-2.5 bg-slate-50 hover:bg-teal-50 rounded-lg group transition-colors"
            >
              <span className="text-sm text-slate-700 group-hover:text-teal-700">{l.label}</span>
              <div className="flex items-center gap-1 text-xs text-slate-400 group-hover:text-teal-600">
                <span className="font-mono">{l.url}</span>
                <ExternalLink className="h-3 w-3" />
              </div>
            </a>
          ))}
        </div>
      </div>
    </div>
  );
}
