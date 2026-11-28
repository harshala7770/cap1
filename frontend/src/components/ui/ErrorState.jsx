import { AlertCircle, RefreshCw } from 'lucide-react';

export default function ErrorState({ error, onRetry, title = 'Something went wrong' }) {
  return (
    <div className="card-p flex flex-col items-center text-center py-10 gap-3">
      <div className="w-12 h-12 bg-red-50 rounded-full flex items-center justify-center">
        <AlertCircle className="h-6 w-6 text-red-500" />
      </div>
      <div>
        <p className="font-semibold text-slate-800">{title}</p>
        <p className="text-sm text-slate-500 mt-1">{error?.message || 'An unexpected error occurred.'}</p>
      </div>
      {onRetry && (
        <button onClick={onRetry} className="btn btn-secondary btn-sm mt-1">
          <RefreshCw className="h-3.5 w-3.5" /> Retry
        </button>
      )}
    </div>
  );
}
