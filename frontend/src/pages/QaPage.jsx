import { useState, useRef, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import EvidencePanel from '../components/EvidencePanel.jsx';
import {
  MessageSquare, Send, ChevronLeft, AlertTriangle, Info,
  CheckCircle, XCircle, ExternalLink, Zap, Database, ChevronDown
} from 'lucide-react';

const SAMPLE_QUESTIONS = [
  "What conditions has this patient been diagnosed with?",
  "What medications is this patient currently taking?",
  "What are this patient's known allergies?",
  "What is the most recent HbA1c value?",
  "Has this patient had any surgical procedures?",
  "What was the reason for the most recent hospital visit?",
  "What are the latest blood pressure readings?",
  "Is there any history of diabetes?",
];

export default function QaPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedEvidence, setSelectedEvidence] = useState(null);
  const [patientName, setPatientName] = useState('');
  const [showSamples, setShowSamples] = useState(true);
  const inputRef = useRef();

  useEffect(() => {
    patientApi.getById(id)
      .then(res => {
        const p = res.data.data;
        setPatientName(p.fullName || `${p.firstName || ''} ${p.lastName || ''}`.trim());
      })
      .catch(() => {});
  }, [id]);

  async function handleAsk(e) {
    e.preventDefault();
    if (!question.trim()) return;
    setLoading(true);
    setError(null);
    setAnswer(null);
    try {
      const res = await patientApi.askQuestion(id, question);
      setAnswer(res.data.data);
      setShowSamples(false);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="max-w-4xl mx-auto">
      {/* Header */}
      <div className="flex items-center gap-3 mb-6">
        <button onClick={() => navigate(`/patients/${id}`)} className="p-2 hover:bg-gray-100 rounded-lg">
          <ChevronLeft className="h-4 w-4" />
        </button>
        <div>
          <h1 className="text-xl font-bold text-gray-900 flex items-center gap-2">
            <MessageSquare className="h-5 w-5 text-blue-600" /> Clinical Q&amp;A
          </h1>
          {patientName && <p className="text-sm text-gray-500">Patient: <strong>{patientName}</strong></p>}
        </div>
      </div>

      {/* Sample questions */}
      {showSamples && (
        <div className="card mb-4">
          <button
            onClick={() => setShowSamples(false)}
            className="flex items-center justify-between w-full text-xs text-gray-500 uppercase tracking-wide font-medium mb-2"
          >
            Sample Questions <ChevronDown className="h-3 w-3" />
          </button>
          <div className="flex flex-wrap gap-2">
            {SAMPLE_QUESTIONS.map((q, i) => (
              <button
                key={i}
                onClick={() => { setQuestion(q); inputRef.current?.focus(); }}
                className="text-xs px-3 py-1.5 bg-gray-100 hover:bg-blue-50 hover:text-blue-700 rounded-full transition-colors text-gray-700"
              >
                {q}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Question input */}
      <form onSubmit={handleAsk} className="card mb-4">
        <div className="flex gap-3">
          <textarea
            ref={inputRef}
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
            placeholder="Ask a clinical question about this patient…"
            className="flex-1 border border-gray-300 rounded-lg p-3 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none"
            rows={3}
            onKeyDown={(e) => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleAsk(e); } }}
          />
          <button
            type="submit"
            disabled={loading || !question.trim()}
            className="btn-primary flex items-center gap-2 self-end disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading
              ? <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
              : <Send className="h-4 w-4" />}
            {loading ? 'Thinking…' : 'Ask'}
          </button>
        </div>
      </form>

      {/* Error */}
      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4 mb-4 flex items-start gap-2">
          <XCircle className="h-5 w-5 text-red-500 flex-shrink-0" />
          <p className="text-sm text-red-700">{error.message}</p>
        </div>
      )}

      {/* Answer */}
      {answer && (
        <div className="space-y-4">
          {/* AI mode badge */}
          <div className="flex items-center gap-2 text-xs">
            {answer.aiEnabled ? (
              <span className="flex items-center gap-1 text-green-700 bg-green-50 border border-green-200 px-2 py-1 rounded-full">
                <Zap className="h-3 w-3" /> AI-Powered · {answer.aiModel}
              </span>
            ) : (
              <span className="flex items-center gap-1 text-gray-600 bg-gray-100 border border-gray-200 px-2 py-1 rounded-full">
                <Database className="h-3 w-3" /> Evidence Retrieval Mode (AI not configured)
              </span>
            )}
          </div>

          {/* Answer card */}
          <div className="card">
            <div className="mb-3 pb-3 border-b border-gray-100">
              <p className="text-xs text-gray-500 uppercase tracking-wide font-medium mb-1">Question</p>
              <p className="text-sm text-gray-700 italic">{answer.question}</p>
            </div>
            <div>
              <p className="text-xs text-gray-500 uppercase tracking-wide font-medium mb-2">Answer</p>
              <p className="text-sm text-gray-900 leading-relaxed whitespace-pre-wrap">{answer.answer}</p>
            </div>

            {/* Status flags */}
            <div className="flex flex-wrap gap-2 mt-4">
              {answer.insufficientEvidence && (
                <span className="badge-yellow flex items-center gap-1">
                  <AlertTriangle className="h-3 w-3" /> Insufficient Evidence
                </span>
              )}
              {answer.hasConflict && (
                <span className="badge-red flex items-center gap-1">
                  <AlertTriangle className="h-3 w-3" /> Conflict Detected
                </span>
              )}
            </div>

            {/* Limitations */}
            {answer.limitations && (
              <div className="mt-3 bg-amber-50 border border-amber-200 rounded-lg p-3 flex items-start gap-2">
                <Info className="h-4 w-4 text-amber-600 flex-shrink-0 mt-0.5" />
                <p className="text-xs text-amber-700">{answer.limitations}</p>
              </div>
            )}
          </div>

          {/* Supporting evidence */}
          {answer.evidence && answer.evidence.length > 0 && (
            <div className="card">
              <h3 className="font-semibold text-gray-900 mb-3 text-sm flex items-center gap-2">
                <CheckCircle className="h-4 w-4 text-green-600" />
                Supporting Evidence ({answer.evidence.length}) — click to view detail
              </h3>
              <div className="space-y-2">
                {answer.evidence.map((ev, i) => (
                  <div
                    key={ev.id || i}
                    className="flex items-start gap-2 p-2 rounded-lg hover:bg-gray-50 cursor-pointer border border-transparent hover:border-gray-200 transition-all"
                    onClick={() => setSelectedEvidence(ev)}
                  >
                    <span className="text-xs font-mono bg-blue-100 text-blue-700 px-1.5 py-0.5 rounded flex-shrink-0 mt-0.5">
                      [{i + 1}]
                    </span>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 mb-0.5">
                        <span className="text-xs font-medium text-gray-500 uppercase">{ev.recordType}</span>
                        {ev.recordDate && (
                          <span className="text-xs text-gray-400">
                            {new Date(ev.recordDate).toLocaleDateString()}
                          </span>
                        )}
                        {ev.clinicalValue && (
                          <span className="text-xs font-mono text-blue-700 bg-blue-50 px-1 rounded">
                            {ev.clinicalValue} {ev.unit}
                          </span>
                        )}
                      </div>
                      <p className="text-xs text-gray-700 line-clamp-2">{ev.chunkText}</p>
                    </div>
                    <ExternalLink className="h-3.5 w-3.5 text-gray-400 flex-shrink-0 mt-1" />
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Evidence summary */}
          {answer.evidenceSummary && (
            <div className="card bg-gray-50">
              <p className="text-xs text-gray-500 uppercase tracking-wide font-medium mb-1">Evidence Summary</p>
              <p className="text-sm text-gray-700">{answer.evidenceSummary}</p>
            </div>
          )}
        </div>
      )}

      {/* Evidence detail panel */}
      {selectedEvidence && (
        <EvidencePanel evidence={selectedEvidence} onClose={() => setSelectedEvidence(null)} />
      )}
    </div>
  );
}
