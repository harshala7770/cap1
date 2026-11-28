import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import { patientName, formatDate, formatNum, formatChange } from '../utils/helpers.js';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import {
  TrendingUp, TrendingDown, Minus, TestTube, AlertTriangle
} from 'lucide-react';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer, ReferenceLine
} from 'recharts';

const CustomTooltip = ({ active, payload, label, unit }) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="bg-white border border-slate-200 shadow-lg rounded-lg p-3 text-xs">
      <p className="font-semibold text-slate-700 mb-1">{label}</p>
      <p className="text-teal-700">Value: <strong>{payload[0]?.value} {unit}</strong></p>
    </div>
  );
};

export default function LabTrendsPage() {
  const { id: routeId } = useParams();
  const [patientId, setPatientId] = useState(routeId || null);
  const [patient, setPatient] = useState(null);
  const [labTypes, setLabTypes] = useState([]);
  const [selectedLab, setSelectedLab] = useState('');
  const [trend, setTrend] = useState(null);
  const [loading, setLoading] = useState(false);
  const [trendLoading, setTrendLoading] = useState(false);

  useEffect(() => { if (routeId) setPatientId(routeId); }, [routeId]);

  useEffect(() => {
    if (!patientId) { setLabTypes([]); setTrend(null); return; }
    setLoading(true);
    Promise.all([
      patientApi.labTypes(patientId),
      patientApi.overview(patientId),
    ]).then(([lRes, oRes]) => {
      const types = lRes.data?.data || lRes.data || [];
      setLabTypes(Array.isArray(types) ? types : []);
      setPatient(oRes.data?.data?.patient || oRes.data?.data || oRes.data);
      setSelectedLab('');
      setTrend(null);
    }).catch(() => setLabTypes([])).finally(() => setLoading(false));
  }, [patientId]);

  useEffect(() => {
    if (!patientId || !selectedLab) { setTrend(null); return; }
    setTrendLoading(true);
    patientApi.labTrend(patientId, selectedLab)
      .then(r => setTrend(r.data?.data || r.data))
      .catch(() => setTrend(null))
      .finally(() => setTrendLoading(false));
  }, [patientId, selectedLab]);

  const dataPoints = trend?.dataPoints || [];
  const chartData = dataPoints.map(dp => ({
    date: formatDate(dp.date),
    value: dp.value != null ? parseFloat(dp.value) : null,
    unit: dp.unit || trend?.unit || '',
  })).filter(d => d.value != null && !isNaN(d.value));

  const first = trend?.firstValue ?? null;
  const last  = trend?.lastValue  ?? null;
  const change = trend?.absoluteChange ?? null;
  const pctChange = trend?.percentageChange ?? null;

  const trendDirection = trend?.trend || null;
  const TrendIcon = trendDirection === 'INCREASING' ? TrendingUp : trendDirection === 'DECREASING' ? TrendingDown : Minus;
  const trendColor = trendDirection === 'INCREASING' ? 'text-orange-600' : trendDirection === 'DECREASING' ? 'text-green-600' : 'text-slate-400';
  const unit = trend?.unit || dataPoints[0]?.unit || '';

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Lab Trends</h1>
        <p className="text-sm text-slate-500 mt-0.5">Track changes in laboratory measurements over time.</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 max-w-xl">
        {!routeId && <PatientSelector value={patientId} onChange={setPatientId} />}
        {labTypes.length > 0 && (
          <div className="relative">
            <TestTube className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400 pointer-events-none" />
            <select
              value={selectedLab}
              onChange={e => setSelectedLab(e.target.value)}
              className="input pl-9 w-full"
            >
              <option value="">Select lab type…</option>
              {labTypes.map(t => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
        )}
      </div>

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2 flex items-center gap-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
          {selectedLab && <span className="badge badge-teal">{selectedLab}</span>}
        </div>
      )}

      {loading && <div className="space-y-3">{[1,2].map(i=><div key={i} className="h-24 bg-slate-100 rounded-lg animate-pulse"/>)}</div>}

      {!loading && !patientId && <EmptyState icon={TrendingUp} title="No patient selected" description="Choose a patient to explore lab trends." />}
      {!loading && patientId && !selectedLab && labTypes.length === 0 && <EmptyState icon={TestTube} title="No lab types available" description="Build evidence for this patient to populate lab data." />}
      {!loading && patientId && labTypes.length > 0 && !selectedLab && (
        <div className="card-p text-center py-8 text-sm text-slate-400">Select a lab type above to view the trend chart.</div>
      )}

      {trendLoading && <div className="h-64 bg-slate-100 rounded-lg animate-pulse" />}

      {!trendLoading && trend && (
        <>
          {/* Stats */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {[
              { label: 'First Value',  value: first != null ? `${formatNum(first, 2)} ${unit}` : '—' },
              { label: 'Latest Value', value: last  != null ? `${formatNum(last, 2)} ${unit}` : '—' },
              { label: 'Change',       value: change != null ? formatChange(change) + ` ${unit}` : '—' },
              { label: '% Change',     value: pctChange != null ? `${formatChange(pctChange)}%` : '—' },
            ].map(s => (
              <div key={s.label} className="card-p">
                <p className="text-xs text-slate-500 mb-1">{s.label}</p>
                <p className="text-xl font-bold text-slate-800">{s.value}</p>
              </div>
            ))}
          </div>

          {/* Trend indicator */}
          <div className="card-p flex items-center gap-3">
            <TrendIcon className={`h-6 w-6 ${trendColor}`} />
            <div>
              <p className="text-sm font-semibold text-slate-700">
                {trendDirection === 'INCREASING' ? 'Increasing trend'
                  : trendDirection === 'DECREASING' ? 'Decreasing trend'
                  : trendDirection === 'STABLE' ? 'Stable'
                  : 'Insufficient data'}
              </p>
              <p className="text-xs text-slate-500">Over {dataPoints.length} measurement{dataPoints.length !== 1 ? 's' : ''}</p>
            </div>
          </div>

          {/* Chart */}
          {chartData.length > 1 && (
            <div className="card-p">
              <h3 className="text-sm font-semibold text-slate-700 mb-4">{selectedLab} Over Time</h3>
              <ResponsiveContainer width="100%" height={260}>
                <LineChart data={chartData} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} />
                  <YAxis tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} axisLine={false} />
                  <Tooltip content={<CustomTooltip unit={unit} />} />
                  <Line
                    type="monotone" dataKey="value"
                    stroke="#0D9488" strokeWidth={2}
                    dot={{ fill: '#0D9488', r: 4 }} activeDot={{ r: 6 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}

          {/* Table */}
          {dataPoints.length > 0 && (
            <div className="card overflow-hidden">
              <div className="px-4 py-3 border-b border-slate-200">
                <h3 className="text-sm font-semibold text-slate-700">Measurement History</h3>
              </div>
              <div className="overflow-x-auto">
                <table className="table">
                  <thead><tr><th>Date</th><th>Value</th><th>Unit</th></tr></thead>
                  <tbody>
                    {dataPoints.map((dp, i) => (
                      <tr key={i}>
                        <td>{formatDate(dp.date)}</td>
                        <td className="font-medium">{dp.value ?? '—'}</td>
                        <td className="text-xs text-slate-400">{dp.unit || unit || '—'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}
