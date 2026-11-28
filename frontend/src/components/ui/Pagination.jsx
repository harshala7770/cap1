import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null;
  return (
    <div className="flex items-center justify-center gap-2 mt-4">
      <button onClick={() => onChange(page - 1)} disabled={page === 0}
        className="p-2 rounded-lg border border-slate-200 hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors">
        <ChevronLeft className="h-4 w-4" />
      </button>
      <span className="text-sm text-slate-600 px-3">
        Page <strong>{page + 1}</strong> of <strong>{totalPages}</strong>
      </span>
      <button onClick={() => onChange(page + 1)} disabled={page >= totalPages - 1}
        className="p-2 rounded-lg border border-slate-200 hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors">
        <ChevronRight className="h-4 w-4" />
      </button>
    </div>
  );
}
