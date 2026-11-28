export function formatDate(d) {
  if (!d) return '—';
  try { return new Date(d).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' }); }
  catch { return d; }
}

export function formatDateTime(d) {
  if (!d) return '—';
  try { return new Date(d).toLocaleString('en-US', { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }); }
  catch { return d; }
}

export function calcAge(birthDate) {
  if (!birthDate) return null;
  return Math.floor((Date.now() - new Date(birthDate)) / (365.25 * 24 * 3600 * 1000));
}

export function patientName(p) {
  if (!p) return '—';
  return p.fullName || `${p.firstName || ''} ${p.lastName || ''}`.trim() || `Patient #${p.id}`;
}

export function formatNum(n, decimals = 1) {
  if (n == null || isNaN(n)) return '—';
  return Number(n).toFixed(decimals);
}

export function formatChange(v) {
  if (v == null) return '—';
  return (v > 0 ? '+' : '') + Number(v).toFixed(2);
}

export const RECORD_COLORS = {
  CONDITION:   { bg: 'bg-purple-50', text: 'text-purple-700', border: 'border-purple-200', dot: 'bg-purple-500' },
  MEDICATION:  { bg: 'bg-green-50',  text: 'text-green-700',  border: 'border-green-200',  dot: 'bg-green-500'  },
  OBSERVATION: { bg: 'bg-blue-50',   text: 'text-blue-700',   border: 'border-blue-200',   dot: 'bg-blue-500'   },
  ALLERGY:     { bg: 'bg-red-50',    text: 'text-red-700',    border: 'border-red-200',     dot: 'bg-red-500'    },
  PROCEDURE:   { bg: 'bg-orange-50', text: 'text-orange-700', border: 'border-orange-200', dot: 'bg-orange-500' },
  ENCOUNTER:   { bg: 'bg-slate-50',  text: 'text-slate-700',  border: 'border-slate-200',  dot: 'bg-slate-400'  },
  DOCUMENT:    { bg: 'bg-amber-50',  text: 'text-amber-700',  border: 'border-amber-200',  dot: 'bg-amber-500'  },
};

export function getRecordColor(type) {
  return RECORD_COLORS[type] || RECORD_COLORS.ENCOUNTER;
}
