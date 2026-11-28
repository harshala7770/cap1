import { X, FileText, Calendar, Tag, Database, Hash } from 'lucide-react';
import { formatDate, getRecordColor } from '../../utils/helpers.js';

export default function EvidenceModal({ evidence, chunk, onClose }) {
  const item = evidence || chunk;
  if (!item) return null;
  const colors = getRecordColor(item.recordType);

  return (
    <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4" onClick={onClose}>
      <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full max-h-[85vh] overflow-y-auto" onClick={e => e.stopPropagation()}>
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
          <div className="flex items-center gap-2">
            <FileText className="h-4 w-4 text-teal-600" />
            <h3 className="font-semibold text-slate-800">Evidence Detail</h3>
          </div>
          <button onClick={onClose} className="p-1.5 hover:bg-slate-100 rounded-lg transition-colors">
            <X className="h-4 w-4 text-slate-500" />
          </button>
        </div>

        <div className="p-6 space-y-4">
          {/* Type + Date */}
          <div className="flex items-center gap-2 flex-wrap">
            <span className={`badge ${colors.bg} ${colors.text} border ${colors.border}`}>
              <Tag className="h-3 w-3" />{item.recordType}
            </span>
            {item.recordDate && (
              <span className="flex items-center gap-1 text-xs text-slate-500">
                <Calendar className="h-3 w-3" />{formatDate(item.recordDate)}
              </span>
            )}
          </div>

          {/* Supporting text */}
          <div className={`rounded-xl p-4 ${colors.bg} border ${colors.border}`}>
            <p className="text-sm text-slate-700 leading-relaxed">{item.chunkText}</p>
          </div>

          {/* Value */}
          {(item.clinicalValue || item.unit) && (
            <div className="flex items-center gap-2 bg-slate-50 rounded-lg p-3">
              <span className="text-xs text-slate-500 font-medium">Clinical Value:</span>
              <span className="font-mono font-semibold text-slate-800">{item.clinicalValue} {item.unit}</span>
            </div>
          )}

          {/* Source doc */}
          {item.sourceDocumentName && (
            <div className="flex items-center gap-2 text-sm">
              <FileText className="h-4 w-4 text-slate-400 flex-shrink-0" />
              <span className="text-slate-500">Source:</span>
              <span className="font-medium text-slate-700">{item.sourceDocumentName}</span>
            </div>
          )}

          {/* IDs */}
          <div className="pt-3 border-t border-slate-100 flex items-center gap-4 text-xs text-slate-400">
            <span className="flex items-center gap-1"><Hash className="h-3 w-3" />Evidence #{item.id}</span>
            <span className="flex items-center gap-1"><Database className="h-3 w-3" />Record #{item.sourceRecordId}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
