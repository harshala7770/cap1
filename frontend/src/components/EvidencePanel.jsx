import { X, FileText, Calendar, Tag, Database } from 'lucide-react';

const RECORD_TYPE_COLORS = {
  CONDITION: 'bg-purple-100 text-purple-800',
  MEDICATION: 'bg-green-100 text-green-800',
  OBSERVATION: 'bg-blue-100 text-blue-800',
  ALLERGY: 'bg-red-100 text-red-800',
  PROCEDURE: 'bg-orange-100 text-orange-800',
  ENCOUNTER: 'bg-gray-100 text-gray-800',
  DOCUMENT: 'bg-yellow-100 text-yellow-800',
};

export default function EvidencePanel({ evidence, onClose }) {
  if (!evidence) return null;
  const colorClass = RECORD_TYPE_COLORS[evidence.recordType] || 'bg-gray-100 text-gray-800';

  return (
    <div className="fixed inset-0 bg-black/50 z-50 flex items-end sm:items-center justify-center p-4" onClick={onClose}>
      <div className="bg-white rounded-xl shadow-xl max-w-lg w-full max-h-[80vh] overflow-y-auto" onClick={e => e.stopPropagation()}>
        <div className="flex items-center justify-between p-4 border-b">
          <h3 className="font-semibold text-gray-900 flex items-center gap-2">
            <FileText className="h-4 w-4 text-blue-600" /> Evidence Detail
          </h3>
          <button onClick={onClose} className="p-1 hover:bg-gray-100 rounded">
            <X className="h-4 w-4" />
          </button>
        </div>
        <div className="p-4 space-y-4">
          <div className="flex items-center gap-2 flex-wrap">
            <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${colorClass}`}>
              <Tag className="h-3 w-3 mr-1" />
              {evidence.recordType}
            </span>
            {evidence.recordDate && (
              <span className="flex items-center gap-1 text-xs text-gray-500">
                <Calendar className="h-3 w-3" />
                {new Date(evidence.recordDate).toLocaleDateString()}
              </span>
            )}
          </div>

          <div className="bg-gray-50 rounded-lg p-3">
            <p className="text-sm text-gray-800 leading-relaxed">{evidence.chunkText}</p>
          </div>

          {(evidence.clinicalValue || evidence.unit) && (
            <div className="flex items-center gap-2 text-sm">
              <span className="font-medium text-gray-700">Value:</span>
              <span className="text-gray-900 font-mono">
                {evidence.clinicalValue} {evidence.unit}
              </span>
            </div>
          )}

          {evidence.sourceDocumentName && (
            <div className="flex items-center gap-2 text-sm">
              <FileText className="h-4 w-4 text-gray-400" />
              <span className="text-gray-600">Source document:</span>
              <span className="font-medium">{evidence.sourceDocumentName}</span>
            </div>
          )}

          <div className="flex items-center gap-2 text-xs text-gray-400 pt-2 border-t">
            <Database className="h-3 w-3" />
            Evidence ID: {evidence.id} | Record ID: {evidence.sourceRecordId}
          </div>
        </div>
      </div>
    </div>
  );
}
