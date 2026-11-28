export default function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="card-p flex flex-col items-center text-center py-12 gap-3">
      {Icon && (
        <div className="w-14 h-14 bg-slate-100 rounded-full flex items-center justify-center">
          <Icon className="h-7 w-7 text-slate-400" />
        </div>
      )}
      <div>
        <p className="font-semibold text-slate-700">{title}</p>
        {description && <p className="text-sm text-slate-500 mt-1 max-w-sm">{description}</p>}
      </div>
      {action && typeof action === 'object' && action.label
        ? <button onClick={action.onClick} className="btn btn-primary text-sm mt-1">{action.label}</button>
        : action
      }
    </div>
  );
}
