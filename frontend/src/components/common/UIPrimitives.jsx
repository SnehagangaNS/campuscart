import { AlertCircle, Loader2, PackageOpen } from 'lucide-react';

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-slate-500">
      <Loader2 className="h-8 w-8 animate-spin text-teal-700" />
      <p className="mt-3 text-sm font-medium">{label}</p>
    </div>
  );
}

export function ErrorAlert({ message, onRetry }) {
  if (!message) return null;
  return (
    <div className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-red-900">
      <AlertCircle className="h-5 w-5 text-red-600 shrink-0 mt-0.5" />
      <div className="flex-1 text-sm">{message}</div>
      {onRetry && (
        <button
          onClick={onRetry}
          className="text-xs font-semibold text-red-700 underline hover:text-red-900"
        >
          Retry
        </button>
      )}
    </div>
  );
}

export function EmptyState({ title = 'Nothing here yet', description, action }) {
  return (
    <div className="card flex flex-col items-center justify-center px-6 py-14 text-center">
      <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-slate-100 text-slate-500">
        <PackageOpen className="h-7 w-7" />
      </div>
      <h3 className="mt-4 text-base font-semibold text-slate-900">{title}</h3>
      {description && <p className="mt-1.5 max-w-md text-sm text-slate-500">{description}</p>}
      {action && <div className="mt-5">{action}</div>}
    </div>
  );
}

export function StatusBadge({ status }) {
  const styles = {
    AVAILABLE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    RESERVED: 'bg-amber-50 text-amber-700 border-amber-200',
    SOLD: 'bg-slate-100 text-slate-700 border-slate-200',
    REMOVED: 'bg-red-50 text-red-700 border-red-200',
    REQUESTED: 'bg-sky-50 text-sky-700 border-sky-200',
    WAITING: 'bg-sky-50 text-sky-700 border-sky-200',
    ACCEPTED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    REJECTED: 'bg-red-50 text-red-700 border-red-200',
    CANCELLED: 'bg-slate-100 text-slate-600 border-slate-200',
    EXPIRED: 'bg-orange-50 text-orange-700 border-orange-200',
    CLOSED: 'bg-slate-100 text-slate-600 border-slate-200',
    COMPLETED: 'bg-teal-50 text-teal-800 border-teal-200',
    PROPOSED: 'bg-sky-50 text-sky-700 border-sky-200',
    RESCHEDULED: 'bg-amber-50 text-amber-700 border-amber-200',
    CONFIRMED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    PENDING_CONFIRMATION: 'bg-amber-50 text-amber-700 border-amber-200',
    OPEN: 'bg-red-50 text-red-700 border-red-200',
    REVIEWED: 'bg-sky-50 text-sky-700 border-sky-200',
    DISMISSED: 'bg-slate-100 text-slate-600 border-slate-200',
    ACTION_TAKEN: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  };

  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${
        styles[status] || 'bg-slate-100 text-slate-700 border-slate-200'
      }`}
    >
      {(status || '').replace(/_/g, ' ')}
    </span>
  );
}
