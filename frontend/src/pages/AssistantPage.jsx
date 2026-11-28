import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import { patientName, formatDate } from '../utils/helpers.js';
import { useApp } from '../context/AppContext.jsx';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EvidenceModal from '../components/ui/EvidenceModal.jsx';
import {
  MessageSquare, Send, Zap, Database, AlertTriangle,
  BookOpen, User, ChevronRight, Info, Layers, Loader2
} from 'lucide-react';

const SUGGESTED = [
  "What is the patient's current diagnosis?",
  "List all active medications with their start dates.",
  "What are the most recent lab results and are any abnormal?",
  "Has the patient had any allergic reactions?",
  "What procedures has this patient undergone?",
  "Summarize this patient's medical history.",
  "Are there any conflicting findings in the records?",
  "What is the trend in the patient's HbA1c levels?",
];

function EvidenceCard({ chunk, onClick }) {
  const typeColors = {
    CONDITION:   'bg-purple-50 text-purple-700 border-purple-200',
    MEDICATION:  'bg-green-50 text-green-700 border-green-200',
    OBSERVATION: 'bg-blue-50 text-blue-700 border-blue-200',
    ALLERGY:     'bg-red-50 text-red-700 border-red-200',
    PROCEDURE:   'bg-orange-50 text-orange-700 border-orange-200',
    ENCOUNTER:   'bg-slate-50 text-slate-700 border-slate-200',
  };
  const cls = typeColors[chunk.recordType] || typeColors.ENCOUNTER;

  return (
    <button
      onClick={() => onClick(chunk)}
      className="w-full text-left p-3 rounded-lg border border-slate-200 hover:border-teal-300 hover:bg-teal-50/50 transition-colors space-y-1.5"
    >
      <div className="flex items-center justify-between">
        <span className={`text-[10px] font-semibold uppercase tracking-wide px-2 py-0.5 rounded border ${cls}`}>
          {chunk.recordType || 'RECORD'}
        </span>
        <span className="text-[10px] text-slate-400">{formatDate(chunk.recordDate)}</span>
      </div>
      <p className="text-xs text-slate-600 line-clamp-3">{chunk.chunkText}</p>
      {chunk.clinicalValue && (
        <p className="text-xs font-medium text-teal-700">Value: {chunk.clinicalValue}</p>
      )}
      <div className="flex items-center gap-1 text-[10px] text-slate-400">
        <Info className="h-3 w-3" />
        Relevance: {chunk.relevanceScore ? `${(chunk.relevanceScore * 100).toFixed(0)}%` : 'N/A'}
      </div>
    </button>
  );
}

export default function AssistantPage() {
  const { id: routeId } = useParams();
  const navigate = useNavigate();
  const { toast } = useApp();
  const [patientId, setPatientId] = useState(routeId || null);
  const [patient, setPatient] = useState(null);
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState(null);
  const [evidence, setEvidence] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedChunk, setSelectedChunk] = useState(null);
  const textareaRef = useRef(null);

  useEffect(() => {
    if (!patientId) { setPatient(null); return; }
    patientApi.overview(patientId)
      .then(r => setPatient(r.data?.data?.patient || r.data?.data || r.data))
      .catch(() => setPatient(null));
  }, [patientId]);

  useEffect(() => {
    if (routeId) setPatientId(routeId);
  }, [routeId]);

  const submit = async () => {
    if (!question.trim() || !patientId || loading) return;
    setLoading(true); setAnswer(null); setEvidence([]);
    try {
      const r = await patientApi.ask(patientId, question.trim(), 10);
      const data = r.data?.data || r.data;
      setAnswer(data);
      setEvidence(data.evidence || data.evidenceChunks || []);
    } catch (e) {
      toast(e.message || 'Query failed', 'error');
    } finally { setLoading(false); }
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); submit(); }
  };

  const handlePatientChange = (pid) => {
    setPatientId(pid);
    setAnswer(null);
    setEvidence([]);
    if (pid) navigate(`/assistant/${pid}`, { replace: true });
    else navigate('/assistant', { replace: true });
  };

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Clinical Assistant</h1>
        <p className="text-sm text-slate-500 mt-0.5">Ask evidence-based questions about a patient's medical history.</p>
      </div>

      {/* Patient selector */}
      {!routeId && (
        <div className="card-p max-w-md">
          <label className="block text-sm font-medium text-slate-700 mb-2">Select Patient</label>
          <PatientSelector value={patientId} onChange={handlePatientChange} />
        </div>
      )}

      {/* Patient context bar */}
      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2 flex items-center justify-between flex-wrap gap-2">
          <div className="flex items-center gap-2">
            <User className="h-4 w-4 text-teal-600" />
            <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
            <span className="badge badge-teal text-[10px]">Active Context</span>
          </div>
          {!routeId && (
            <button onClick={() => handlePatientChange(null)} className="text-xs text-teal-600 hover:text-teal-800">Change patient</button>
          )}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Q&A */}
        <div className="lg:col-span-2 space-y-4">
          {/* Suggested questions */}
          {!answer && !loading && (
            <div className="card-p">
              <p className="text-sm font-medium text-slate-700 mb-3 flex items-center gap-2">
                <BookOpen className="h-4 w-4 text-teal-600" /> Suggested Questions
              </p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {SUGGESTED.map(q => (
                  <button
                    key={q}
                    onClick={() => { setQuestion(q); textareaRef.current?.focus(); }}
                    disabled={!patientId}
                    className="text-left text-xs text-slate-600 p-2.5 rounded-lg border border-slate-200 hover:border-teal-300 hover:bg-teal-50 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                  >
                    {q}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Input */}
          <div className="card-p space-y-3">
            <label className="block text-sm font-medium text-slate-700">Your Question</label>
            <textarea
              ref={textareaRef}
              className="input w-full resize-none"
              rows={3}
              placeholder={patientId ? "Ask about this patient's medical history…" : "Select a patient first…"}
              value={question}
              onChange={e => setQuestion(e.target.value)}
              onKeyDown={handleKeyDown}
              disabled={!patientId || loading}
            />
            <div className="flex items-center justify-between">
              <p className="text-xs text-slate-400">Enter to submit · Shift+Enter for new line</p>
              <button
                onClick={submit}
                disabled={!patientId || !question.trim() || loading}
                className="btn btn-primary flex items-center gap-2 text-sm"
              >
                {loading ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <Send className="h-3.5 w-3.5" />}
                {loading ? 'Analyzing…' : 'Submit'}
              </button>
            </div>
          </div>

          {/* Answer */}
          {loading && (
            <div className="card-p space-y-3">
              <div className="h-4 bg-slate-200 rounded animate-pulse w-1/3" />
              <div className="h-3 bg-slate-100 rounded animate-pulse" />
              <div className="h-3 bg-slate-100 rounded animate-pulse w-5/6" />
              <div className="h-3 bg-slate-100 rounded animate-pulse w-4/6" />
            </div>
          )}

          {answer && !loading && (
            <div className="card-p space-y-4">
              <div className="flex items-center justify-between flex-wrap gap-2">
                <div className="flex items-center gap-2">
                  {answer.aiEnabled || answer.aiGenerated
                    ? <span className="flex items-center gap-1 badge badge-teal"><Zap className="h-3 w-3" /> Gemini AI</span>
                    : <span className="flex items-center gap-1 badge badge-slate"><Database className="h-3 w-3" /> Evidence Retrieval</span>
                  }
                  {answer.hasConflict && <span className="flex items-center gap-1 badge badge-red"><AlertTriangle className="h-3 w-3" /> Conflict Detected</span>}
                  {answer.insufficientEvidence && <span className="badge badge-amber">Insufficient Evidence</span>}
                </div>
                <span className="text-xs text-slate-400">{evidence.length} evidence source{evidence.length !== 1 ? 's' : ''}</span>
              </div>

              <div className="prose prose-sm max-w-none">
                <p className="text-slate-800 leading-relaxed whitespace-pre-wrap">{answer.answer || answer.text}</p>
              </div>

              {answer.limitations && (
                <div className="bg-amber-50 border border-amber-200 rounded-lg p-3">
                  <p className="text-xs font-semibold text-amber-700 mb-1">Limitations</p>
                  <ul className="list-disc list-inside space-y-0.5">
                    {(Array.isArray(answer.limitations) ? answer.limitations : [answer.limitations])
                      .map((l, i) => <li key={i} className="text-xs text-amber-700">{l}</li>)}
                  </ul>
                </div>
              )}

              {answer.disclaimer && (
                <p className="text-[11px] text-slate-400 italic border-t border-slate-100 pt-3">{answer.disclaimer}</p>
              )}
            </div>
          )}

          {!answer && !loading && !patientId && (
            <div className="card-p text-center py-10">
              <MessageSquare className="h-10 w-10 text-slate-200 mx-auto mb-3" />
              <p className="text-sm text-slate-500">Select a patient to begin asking questions.</p>
            </div>
          )}
        </div>

        {/* Right: Evidence panel */}
        <div className="space-y-3">
          <h2 className="text-sm font-semibold text-slate-700 flex items-center gap-2">
            <Layers className="h-4 w-4 text-teal-600" /> Evidence Sources
            {evidence.length > 0 && <span className="badge badge-teal">{evidence.length}</span>}
          </h2>
          {evidence.length === 0
            ? (
              <div className="card-p text-center py-10">
                <Layers className="h-8 w-8 text-slate-200 mx-auto mb-2" />
                <p className="text-xs text-slate-400">Evidence will appear here after you submit a question.</p>
              </div>
            )
            : evidence.map((chunk, i) => (
              <EvidenceCard key={i} chunk={chunk} onClick={setSelectedChunk} />
            ))
          }
        </div>
      </div>

      {selectedChunk && (
        <EvidenceModal chunk={selectedChunk} onClose={() => setSelectedChunk(null)} />
      )}
    </div>
  );
}
