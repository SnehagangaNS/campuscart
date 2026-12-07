import { useCallback, useEffect, useState } from 'react';
import { AlertTriangle, CheckCircle2, Package, ShieldCheck, Trash2, Users } from 'lucide-react';
import { adminService } from '../../services/campusCartServices';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage, formatCurrency, formatDate } from '../../utils/formatters';
import { ErrorAlert, LoadingSpinner, StatusBadge } from '../../components/common/UIPrimitives';

export default function AdminDashboardPage() {
  const { showToast } = useToast();

  const [tab, setTab] = useState('students');
  const [stats, setStats] = useState(null);
  const [students, setStudents] = useState([]);
  const [products, setProducts] = useState([]);
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [dash, studs, prods, reps] = await Promise.all([
        adminService.getDashboard(),
        adminService.getStudents(),
        adminService.getProducts(),
        adminService.getReports(),
      ]);
      setStats(dash);
      setStudents(studs);
      setProducts(prods);
      setReports(reps);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleToggleStudent = async (student) => {
    try {
      if (student.enabled) {
        await adminService.disableStudent(student.id);
        showToast(`Disabled account for ${student.fullName}`);
      } else {
        await adminService.enableStudent(student.id);
        showToast(`Enabled account for ${student.fullName}`);
      }
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleRemoveProduct = async (productId) => {
    if (!window.confirm('Remove this product listing from the marketplace?')) return;
    try {
      await adminService.removeProduct(productId);
      showToast('Listing removed.');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleUpdateReport = async (reportId, status) => {
    try {
      await adminService.updateReport(reportId, {
        status,
        adminNotes: `Updated by admin to ${status}`,
      });
      showToast(`Report marked as ${status}.`);
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading admin dashboard..." />;

  return (
    <div className="mx-auto max-w-7xl space-y-8 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-amber-50 text-amber-700">
          <ShieldCheck className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Admin Dashboard</h1>
          <p className="text-sm text-slate-500">
            Campus-wide moderation, student account management, and marketplace health
          </p>
        </div>
      </div>

      {error && <ErrorAlert message={error} onRetry={loadAll} />}

      {stats && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          {[
            { label: 'Registered Students', value: stats.totalRegisteredStudents, icon: Users },
            { label: 'Active Listings', value: stats.totalActiveListings, icon: Package },
            { label: 'Completed Sales', value: stats.totalCompletedTransactions, icon: CheckCircle2 },
            { label: 'Pending Requests', value: stats.totalPendingPurchaseRequests, icon: Package },
            { label: 'Open Reports', value: stats.totalOpenReports, icon: AlertTriangle },
          ].map((card) => (
            <div key={card.label} className="card p-5">
              <div className="flex items-center justify-between text-slate-500">
                <span className="text-xs font-semibold uppercase tracking-wider">{card.label}</span>
                <card.icon className="h-4 w-4 text-teal-700" />
              </div>
              <p className="mt-2 text-2xl font-extrabold text-slate-900">{card.value}</p>
            </div>
          ))}
        </div>
      )}

      {/* Tabs */}
      <div className="flex flex-wrap gap-2">
        {[
          { id: 'students', label: `Students (${students.length})` },
          { id: 'products', label: `Product Listings (${products.length})` },
          { id: 'reports', label: `Reported Products (${reports.length})` },
        ].map((t) => (
          <button
            key={t.id}
            onClick={() => setTab(t.id)}
            className={`rounded-xl px-4 py-2 text-sm font-semibold transition ${
              tab === t.id
                ? 'bg-teal-700 text-white'
                : 'border border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'students' && (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">USN / ID</th>
                <th className="px-4 py-3">Dept</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {students.map((s) => (
                <tr key={s.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{s.fullName}</td>
                  <td className="px-4 py-3 text-slate-600">{s.email}</td>
                  <td className="px-4 py-3 font-mono text-xs">{s.studentId}</td>
                  <td className="px-4 py-3 text-slate-600">{s.department}</td>
                  <td className="px-4 py-3">{s.role}</td>
                  <td className="px-4 py-3">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                        s.enabled ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700'
                      }`}
                    >
                      {s.enabled ? 'Active' : 'Disabled'}
                    </span>
                  </td>
                  <td className="px-4 py-3">
                    {s.role !== 'ADMIN' && (
                      <button
                        onClick={() => handleToggleStudent(s)}
                        className="text-xs font-semibold text-teal-700 hover:underline"
                      >
                        {s.enabled ? 'Disable' : 'Enable'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'products' && (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Title</th>
                <th className="px-4 py-3">Seller</th>
                <th className="px-4 py-3">Category</th>
                <th className="px-4 py-3">Price</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Listed</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {products.map((p) => (
                <tr key={p.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{p.title}</td>
                  <td className="px-4 py-3 text-slate-600">{p.sellerName}</td>
                  <td className="px-4 py-3 text-slate-600">{p.categoryName}</td>
                  <td className="px-4 py-3 font-semibold">{formatCurrency(p.price)}</td>
                  <td className="px-4 py-3"><StatusBadge status={p.status} /></td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(p.createdAt)}</td>
                  <td className="px-4 py-3">
                    {p.status !== 'REMOVED' && (
                      <button
                        onClick={() => handleRemoveProduct(p.id)}
                        className="inline-flex items-center gap-1 text-xs font-semibold text-red-600 hover:underline"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                        Remove
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'reports' && (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Product</th>
                <th className="px-4 py-3">Reporter</th>
                <th className="px-4 py-3">Reason</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {reports.map((r) => (
                <tr key={r.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{r.productTitle}</td>
                  <td className="px-4 py-3 text-slate-600">{r.reporterName}</td>
                  <td className="px-4 py-3 text-slate-600">
                    <p className="font-medium">{r.reason}</p>
                    {r.details && <p className="text-xs text-slate-400">{r.details}</p>}
                  </td>
                  <td className="px-4 py-3"><StatusBadge status={r.status} /></td>
                  <td className="px-4 py-3 space-x-2">
                    <button
                      onClick={() => handleUpdateReport(r.id, 'ACTION_TAKEN')}
                      className="text-xs font-semibold text-red-600 hover:underline"
                    >
                      Remove Listing
                    </button>
                    <button
                      onClick={() => handleUpdateReport(r.id, 'DISMISSED')}
                      className="text-xs font-semibold text-slate-600 hover:underline"
                    >
                      Dismiss
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
