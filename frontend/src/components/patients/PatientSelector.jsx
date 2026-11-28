import { useState, useEffect } from 'react';
import { patientApi } from '../../services/api.js';
import { patientName, calcAge } from '../../utils/helpers.js';
import { User } from 'lucide-react';

export default function PatientSelector({ value, onChange, placeholder = 'Select a patient...' }) {
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    patientApi.list(0, 100, '').then(r => {
      const list = r.data?.data?.content || r.data?.data || [];
      setPatients(Array.isArray(list) ? list : []);
    }).catch(() => setPatients([])).finally(() => setLoading(false));
  }, []);

  return (
    <div className="relative">
      <User className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400 pointer-events-none" />
      <select
        value={value || ''}
        onChange={e => onChange(e.target.value || null)}
        className="input pl-9 pr-4 w-full"
        disabled={loading}
      >
        <option value="">{loading ? 'Loading patients…' : placeholder}</option>
        {patients.map(p => (
          <option key={p.id} value={p.id}>
            {patientName(p)} — {p.gender || 'Unknown'}{calcAge(p.birthDate) ? `, ${calcAge(p.birthDate)} yrs` : ''}
          </option>
        ))}
      </select>
    </div>
  );
}
