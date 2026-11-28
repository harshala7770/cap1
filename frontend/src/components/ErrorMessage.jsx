import { AlertCircle } from 'lucide-react';

export default function ErrorMessage({ error, retry }) {
  return (
    <div className="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
      <AlertCircle className="h-5 w-5 text-red-500 mt-0.5 flex-shrink-0" />
      <div className="flex-1">
        <p className="text-sm font-medium text-red-800">Error</p>
        <p className="text-sm text-red-600 mt-1">{error?.message || error || 'An error occurred'}</p>
        {retry && (
          <button onClick={retry} className="mt-2 text-xs text-red-700 underline hover:no-underline">
            Try again
          </button>
        )}
      </div>
    </div>
  );
}
