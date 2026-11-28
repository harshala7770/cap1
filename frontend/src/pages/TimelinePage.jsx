import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import { patientName, formatDate, getRecordColor } from '../utils/helpers.js';
import PatientSelector from '../components/patients/PatientSelector.jsx';
import EmptyState from '../components/ui/EmptyState.jsx';
import { Clock, Activity, Pill, TestTube, Stethoscope, Hammer, AlertTriangle, FileText } from 'lucide-react';

const TYPE_ICONS = {
  CONDITION:   Activity,
  MEDICATION:  Pill,
  OBSERVATION: TestTube,
  ENCOUNTER:   Stethoscope,
  PROCEDURE:   Hammer,
  ALLERGY:     AlertTriangle,
  DOCUMENT:    FileText,
};

const ALL_TYPES = ['ALL', 'CONDITION', 'MEDICATION', 'OBSERVATION', 'ENCOUNTER', 'PROCEDURE', 'ALLERGY'];

export default function TimelinePage() {
  const { id: routeId } = useParams();
  const [patientId, setPatientId] = useState(routeId || null);
  const [patient, setPatient] = useState(null);
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [filter, setFilter] = useState('ALL');

  useEffect(() => { if (routeId) setPatientId(routeId); }, [routeId]);

  useEffect(() => {
    if (!patientId) { setEvents([]); return; }
    setLoading(true);
    Promise.all([
      patientApi.timeline(patientId),
      patientApi.overview(patientId),
    ]).then(([tRes, oRes]) => {
      const tl = tRes.data?.data || tRes.data || [];
      setEvents(Array.isArray(tl) ? tl : []);
      setPatient(oRes.data?.data?.patient || oRes.data?.data || oRes.data);
    }).catch(() => setEvents([])).finally(() => setLoading(false));
  }, [patientId]);

  const filtered = filter === 'ALL' ? events : events.filter(e => e.eventType === filter);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-slate-800">Medical Timeline</h1>
        <p className="text-sm text-slate-500 mt-0.5">Chronological view of a patient's medical history.</p>
      </div>

      {!routeId && (
        <div className="max-w-sm">
          <PatientSelector value={patientId} onChange={setPatientId} />
        </div>
      )}

      {patient && (
        <div className="bg-teal-50 border border-teal-200 rounded-lg px-4 py-2">
          <span className="text-sm font-medium text-teal-800">{patientName(patient)}</span>
          <span className="text-xs text-teal-600 ml-2">· {events.length} events</span>
        </div>
      )}

      {events.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {ALL_TYPES.map(t => (
            <button
              key={t}
              onClick={() => setFilter(t)}
              className={`px-3 py-1 text-xs font-medium rounded-full border transition-colors ${
                filter === t
                  ? 'bg-teal-600 text-white border-teal-600'
                  : 'bg-white text-slate-600 border-slate-200 hover:border-slate-300'
              }`}
            >
              {t}
              {t !== 'ALL' && <span className="ml-1 opacity-60">{events.filter(e => e.eventType === t).length}</span>}
            </button>
          ))}
        </div>
      )}

      {loading && <div className="space-y-3">{[1,2,3,4,5].map(i=><div key={i} className="h-16 bg-slate-100 rounded-lg animate-pulse"/>)}</div>}
      {!loading && !patientId && <EmptyState icon={Clock} title="No patient selected" description="Choose a patient to view their timeline." />}
      {!loading && patientId && events.length === 0 && <EmptyState icon={Clock} title="No timeline events" description="Build evidence for this patient to populate the timeline." />}

      {!loading && filtered.length > 0 && (
        <div className="relative">
          <div className="absolute left-5 top-0 bottom-0 w-0.5 bg-slate-200" />
          <div className="space-y-3">
            {filtered.map((event, i) => {
              const col = getRecordColor(event.eventType);
              const Icon = TYPE_ICONS[event.eventType] || Clock;
              return (
                <div key={i} className="relative flex gap-4 pl-12">
                  <div className={`absolute left-2 w-7 h-7 rounded-full border-2 border-white flex items-center justify-center ${col.dot} flex-shrink-0`}>
                    <Icon className="h-3.5 w-3.5 text-white" />
                  </div>
                  <div className={`flex-1 card-p ${col.bg} border ${col.border}`}>
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2 mb-0.5">
                          <span className={`text-[10px] font-semibold uppercase tracking-wide ${col.text}`}>{event.eventType}</span>
                          <span className="text-xs text-slate-400">{formatDate(event.eventDate)}</span>
                        </div>
                        <p className="text-sm font-medium text-slate-800 truncate">{event.title}</p>
                        {event.description && <p className="text-xs text-slate-500 mt-0.5 line-clamp-2">{event.description}</p>}
                      </div>
                      {event.value && (
                        <span className={`text-sm font-bold ${col.text} flex-shrink-0`}>{event.value} {event.unit || ''}</span>
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}
