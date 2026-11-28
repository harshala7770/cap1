import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { patientApi } from '../services/api.js';
import { patientName, calcAge, formatDate } from '../utils/helpers.js';
import { useApp } from '../context/AppContext.jsx';
import { SkeletonCard } from '../components/ui/Skeleton.jsx';
import ErrorState from '../components/ui/ErrorState.jsx';
import {
  Activity, Pill, TestTube, Stethoscope, AlertTriangle,
  MessageSquare, Clock, ArrowLeft, Layers, Hammer
} from 'lucide-react';

const TABS = ['Summary', 'Conditions', 'Medications', 'Observations', 'Encounters', 'Procedures', 'Allergies'];

export default function PatientDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { toast } = useApp();
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [activeTab, setActiveTab] = useState('Summary');
  const [tabData, setTabData] = useState({});
  const [tabLoading, setTabLoading] = useState(false);
  const [building, setBuilding] = useState(false);

  useEffect(() => {
    setLoading(true); setError(null);
    patientApi.overview(id)
      .then(r => setOverview(r.data?.data || r.data))
      .catch(e => setError(e.message))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => {
    if (activeTab === 'Summary' || tabData[activeTab]) return;
    setTabLoading(true);
    const loaders = {
      Conditions:   () => patientApi.conditions(id),
      Medications:  () => patientApi.medications(id),
      Observations: () => patientApi.observations(id),
      Encounters:   () => patientApi.encounters(id),
      Procedures:   () => patientApi.procedures(id),
      Allergies:    () => patientApi.allergies(id),
    };
    loaders[activeTab]?.()
      .then(r => {
        const d = r.data?.data?.content || r.data?.data || r.data;
        setTabData(prev => ({ ...prev, [activeTab]: Array.isArray(d) ? d : [] }));
      })
      .catch(() => setTabData(prev => ({ ...prev, [activeTab]: [] })))
      .finally(() => setTabLoading(false));
  }, [activeTab, id]);

  const buildEvidence = async () => {
    setBuilding(true);
    try {
      await patientApi.buildEvidence(id);
      toast('Evidence chunks built successfully', 'success');
    } catch (e) { toast(e.message || 'Build failed', 'error'); }
    finally { setBuilding(false); }
  };

  if (loading) return <div className="grid grid-cols-2 md:grid-cols-4 gap-4">{[...Array(8)].map((_,i)=><SkeletonCard key={i}/>)}</div>;
  if (error) return <ErrorState message={error} onRetry={() => window.location.reload()} />;
  if (!overview) return null;

  const p = overview.patient || overview;
  const name = patientName(p);
  const age  = calcAge(p.birthDate);

  const statCards = [
    { label: 'Encounters',   value: overview.encounterCount,   icon: Stethoscope, color: 'text-slate-600 bg-slate-100' },
    { label: 'Conditions',   value: overview.conditionCount,   icon: Activity,    color: 'text-purple-600 bg-purple-50' },
    { label: 'Medications',  value: overview.medicationCount,  icon: Pill,        color: 'text-green-600 bg-green-50' },
    { label: 'Observations', value: overview.observationCount, icon: TestTube,    color: 'text-blue-600 bg-blue-50' },
    { label: 'Procedures',   value: overview.procedureCount,   icon: Hammer,      color: 'text-orange-600 bg-orange-50' },
    { label: 'Allergies',    value: overview.allergyCount,     icon: AlertTriangle, color: 'text-red-600 bg-red-50' },
  ];

  return (
    <div className="space-y-5">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-sm text-slate-500 hover:text-slate-700">
        <ArrowLeft className="h-3.5 w-3.5" /> Back
      </button>

      <div className="card-p">
        <div className="flex flex-wrap items-start gap-4 justify-between">
          <div className="flex items-center gap-4">
            <div className="w-14 h-14 bg-teal-100 rounded-full flex items-center justify-center text-teal-700 text-xl font-bold">
              {name.charAt(0).toUpperCase()}
            </div>
            <div>
              <h1 className="text-lg font-bold text-slate-800">{name}</h1>
              <div className="flex flex-wrap gap-2 mt-1">
                {age && <span className="badge badge-teal">{age} years</span>}
                {p.gender && <span className="badge badge-slate capitalize">{p.gender}</span>}
                {p.race && <span className="badge badge-slate">{p.race}</span>}
                {p.city && <span className="text-xs text-slate-500">{p.city}, {p.state}</span>}
              </div>
            </div>
          </div>
          <div className="flex flex-wrap gap-2">
            <button onClick={buildEvidence} disabled={building} className="btn btn-secondary flex items-center gap-2 text-sm">
              <Layers className={`h-3.5 w-3.5 ${building ? 'animate-spin' : ''}`} />
              {building ? 'Building…' : 'Build Evidence'}
            </button>
            <button onClick={() => navigate(`/timeline/${id}`)} className="btn btn-secondary flex items-center gap-2 text-sm">
              <Clock className="h-3.5 w-3.5" /> Timeline
            </button>
            <button onClick={() => navigate(`/assistant/${id}`)} className="btn btn-primary flex items-center gap-2 text-sm">
              <MessageSquare className="h-3.5 w-3.5" /> Ask AI
            </button>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3">
        {statCards.map(s => (
          <div key={s.label} className="card-p text-center">
            <div className={`w-8 h-8 rounded-lg flex items-center justify-center mx-auto mb-2 ${s.color}`}>
              <s.icon className="h-4 w-4" />
            </div>
            <p className="text-xl font-bold text-slate-800">{s.value ?? '—'}</p>
            <p className="text-xs text-slate-500 mt-0.5">{s.label}</p>
          </div>
        ))}
      </div>

      <div className="card overflow-hidden">
        <div className="border-b border-slate-200 overflow-x-auto">
          <nav className="flex gap-1 px-4 pt-2">
            {TABS.map(t => (
              <button key={t} onClick={() => setActiveTab(t)}
                className={`px-3 py-2 text-sm font-medium rounded-t-lg border-b-2 transition-colors whitespace-nowrap ${
                  activeTab === t ? 'border-teal-600 text-teal-700' : 'border-transparent text-slate-500 hover:text-slate-700'
                }`}
              >{t}</button>
            ))}
          </nav>
        </div>
        <div className="p-4">
          {activeTab === 'Summary' && (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {[
                { title: 'Demographics', rows: [['Date of Birth', formatDate(p.birthDate)], ['Gender', p.gender], ['Race', p.race], ['Ethnicity', p.ethnicity], ['Marital Status', p.maritalStatus]] },
                { title: 'Address', rows: [['City', p.city], ['State', p.state], ['Zip', p.zip], ['Address', p.address]] },
              ].map(sec => (
                <div key={sec.title}>
                  <h3 className="text-sm font-semibold text-slate-700 mb-2">{sec.title}</h3>
                  {sec.rows.map(([lbl, val]) => (
                    <div key={lbl} className="flex justify-between py-2 border-b border-slate-100 last:border-0">
                      <span className="text-xs text-slate-500">{lbl}</span>
                      <span className="text-sm font-medium text-slate-700">{val || '—'}</span>
                    </div>
                  ))}
                </div>
              ))}
            </div>
          )}

          {activeTab !== 'Summary' && (
            tabLoading
              ? <div className="space-y-2">{[1,2,3,4,5].map(i=><div key={i} className="h-10 bg-slate-100 rounded animate-pulse"/>)}</div>
              : !tabData[activeTab]?.length
                ? <p className="text-sm text-slate-400 py-6 text-center">No {activeTab.toLowerCase()} records found.</p>
                : (
                  <div className="overflow-x-auto">
                    <table className="table">
                      <thead><tr>
                        {activeTab === 'Conditions'   && <><th>Condition</th><th>SNOMED Code</th><th>Start Date</th><th>End Date</th><th>Status</th></>}
                        {activeTab === 'Medications'  && <><th>Medication</th><th>Start Date</th><th>End Date</th><th>Reason</th></>}
                        {activeTab === 'Observations' && <><th>Observation</th><th>Value</th><th>Unit</th><th>Date</th><th>Abnormal</th></>}
                        {activeTab === 'Encounters'   && <><th>Description</th><th>Class</th><th>Start</th><th>End</th></>}
                        {activeTab === 'Procedures'   && <><th>Procedure</th><th>SNOMED Code</th><th>Date</th><th>Reason</th></>}
                        {activeTab === 'Allergies'    && <><th>Allergen</th><th>Type</th><th>Severity</th><th>Reaction</th><th>Start</th></>}
                      </tr></thead>
                      <tbody>
                        {tabData[activeTab].map((row, i) => (
                          <tr key={i}>
                            {activeTab === 'Conditions'   && <><td className="font-medium">{row.conditionDescription}</td><td className="text-xs font-mono text-slate-400">{row.snomedCode || '—'}</td><td>{formatDate(row.startDate)}</td><td>{formatDate(row.stopDate) || '—'}</td><td><span className={`badge ${row.stopDate ? 'badge-slate' : 'badge-teal'}`}>{row.stopDate ? 'Resolved' : 'Active'}</span></td></>}
                            {activeTab === 'Medications'  && <><td className="font-medium">{row.medicationDescription}</td><td>{formatDate(row.startDate)}</td><td>{formatDate(row.stopDate) || '—'}</td><td className="text-sm text-slate-500">{row.reasonDescription || '—'}</td></>}
                            {activeTab === 'Observations' && <><td className="font-medium">{row.observationDescription}</td><td className={`font-medium ${row.isAbnormal ? 'text-red-600' : ''}`}>{row.observationValue ?? '—'}</td><td className="text-xs text-slate-400">{row.unit || '—'}</td><td>{formatDate(row.observationDate)}</td><td>{row.isAbnormal != null ? <span className={`badge ${row.isAbnormal ? 'badge-red' : 'badge-teal'}`}>{row.isAbnormal ? 'ABNORMAL' : 'NORMAL'}</span> : '—'}</td></>}
                            {activeTab === 'Encounters'   && <><td className="font-medium">{row.encounterDescription || row.encounterClass}</td><td>{row.encounterClass || '—'}</td><td>{formatDate(row.startDate)}</td><td>{formatDate(row.stopDate) || '—'}</td></>}
                            {activeTab === 'Procedures'   && <><td className="font-medium">{row.procedureDescription}</td><td className="text-xs font-mono text-slate-400">{row.snomedCode || '—'}</td><td>{formatDate(row.procedureDate)}</td><td className="text-sm text-slate-500">{row.reasonDescription || '—'}</td></>}
                            {activeTab === 'Allergies'    && <><td className="font-medium">{row.allergyDescription}</td><td>{row.allergyType || '—'}</td><td>{row.severity ? <span className={`badge ${row.severity === 'SEVERE' ? 'badge-red' : 'badge-amber'}`}>{row.severity}</span> : '—'}</td><td className="text-sm text-slate-500">{row.reactionDescription || '—'}</td><td>{formatDate(row.startDate)}</td></>}
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )
          )}
        </div>
      </div>
    </div>
  );
}
