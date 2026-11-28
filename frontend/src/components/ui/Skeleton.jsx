export function Skeleton({ className = 'h-4 w-full' }) {
  return <div className={`bg-slate-200 rounded animate-pulse ${className}`} />;
}

export function SkeletonCard({ rows = 3 }) {
  return (
    <div className="card-p space-y-3">
      <Skeleton className="h-5 w-32" />
      {Array.from({ length: rows }).map((_, i) => <Skeleton key={i} className={`h-4 ${i % 2 === 0 ? 'w-full' : 'w-3/4'}`} />)}
    </div>
  );
}

export function SkeletonTable({ rows = 5, cols = 4 }) {
  return (
    <div className="table-container">
      <table className="table">
        <thead><tr>{Array.from({ length: cols }).map((_, i) => <th key={i}><Skeleton className="h-3 w-16" /></th>)}</tr></thead>
        <tbody>
          {Array.from({ length: rows }).map((_, i) => (
            <tr key={i}>{Array.from({ length: cols }).map((_, j) => <td key={j}><Skeleton className={`h-4 ${j === 0 ? 'w-24' : 'w-full'}`} /></td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
