import { useNavigate } from 'react-router-dom';
import { User, Calendar, MapPin, MessageSquare } from 'lucide-react';

export default function PatientCard({ patient }) {
  const navigate = useNavigate();
  const age = patient.birthDate
    ? Math.floor((new Date() - new Date(patient.birthDate)) / (365.25 * 24 * 3600 * 1000))
    : null;

  const name = patient.fullName || `${patient.firstName || ''} ${patient.lastName || ''}`.trim();

  return (
    <div
      className="card hover:shadow-md transition-shadow cursor-pointer group"
      onClick={() => navigate(`/patients/${patient.id}`)}
    >
      <div className="flex items-start gap-3">
        <div className="bg-blue-100 rounded-full p-2 flex-shrink-0">
          <User className="h-5 w-5 text-blue-600" />
        </div>
        <div className="flex-1 min-w-0">
          <h3 className="font-semibold text-gray-900 group-hover:text-blue-600 transition-colors truncate">
            {name}
          </h3>
          <div className="mt-1 space-y-1">
            {age !== null && (
              <div className="flex items-center gap-1 text-xs text-gray-500">
                <Calendar className="h-3 w-3" />
                Age {age} · {patient.gender === 'M' ? 'Male' : patient.gender === 'F' ? 'Female' : patient.gender || 'Unknown'}
              </div>
            )}
            {(patient.city || patient.state) && (
              <div className="flex items-center gap-1 text-xs text-gray-500">
                <MapPin className="h-3 w-3" />
                {[patient.city, patient.state].filter(Boolean).join(', ')}
              </div>
            )}
          </div>
        </div>
        <button
          className="opacity-0 group-hover:opacity-100 transition-opacity btn-primary text-xs py-1 px-2 flex items-center gap-1 flex-shrink-0"
          onClick={(e) => { e.stopPropagation(); navigate(`/patients/${patient.id}/qa`); }}
        >
          <MessageSquare className="h-3 w-3" /> Ask
        </button>
      </div>
      {patient.syntheaId?.startsWith('DEMO-') && (
        <div className="mt-2 pt-2 border-t border-gray-100">
          <span className="badge-yellow text-xs">DEMO</span>
        </div>
      )}
    </div>
  );
}
