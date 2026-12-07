import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Edit3, Save, User } from 'lucide-react';
import {
  chatService,
  productService,
  purchaseRequestService,
  studentService,
  transactionService,
  wishlistService,
} from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage, formatCurrency, formatDate } from '../../utils/formatters';
import ProductCard from '../../components/ProductCard/ProductCard';
import { EmptyState, ErrorAlert, LoadingSpinner, StatusBadge } from '../../components/common/UIPrimitives';

export default function ProfilePage() {
  const { user, updateUser } = useAuth();
  const { showToast } = useToast();

  const [activeTab, setActiveTab] = useState('listings');
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({
    fullName: user?.fullName || '',
    department: user?.department || '',
    semester: String(user?.semester || 1),
    phoneNumber: user?.phoneNumber || '',
    bio: user?.bio || '',
  });
  const [saving, setSaving] = useState(false);

  const [listings, setListings] = useState([]);
  const [wishlist, setWishlist] = useState([]);
  const [sentRequests, setSentRequests] = useState([]);
  const [receivedRequests, setReceivedRequests] = useState([]);
  const [conversations, setConversations] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadSections = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [myList, myWish, sent, received, convs, txs] = await Promise.all([
        productService.getMyListings(),
        wishlistService.getAll(),
        purchaseRequestService.getAll('sent'),
        purchaseRequestService.getAll('received'),
        chatService.getConversations(),
        transactionService.getAll(),
      ]);
      setListings(myList);
      setWishlist(myWish);
      setSentRequests(sent);
      setReceivedRequests(received);
      setConversations(convs);
      setTransactions(txs);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSections();
  }, [loadSections]);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await studentService.updateProfile({
        fullName: form.fullName,
        department: form.department,
        semester: Number(form.semester),
        phoneNumber: form.phoneNumber,
        bio: form.bio,
      });
      updateUser(updated);
      setEditing(false);
      showToast('Profile updated!');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const tabs = [
    { id: 'listings', label: `My Listings (${listings.length})` },
    { id: 'wishlist', label: `My Wishlist (${wishlist.length})` },
    { id: 'requests', label: `My Requests (${sentRequests.length})` },
    { id: 'sales', label: `My Sales (${receivedRequests.length})` },
    { id: 'chats', label: `Conversations (${conversations.length})` },
    { id: 'transactions', label: `Transactions (${transactions.length})` },
  ];

  return (
    <div className="mx-auto max-w-7xl space-y-8 px-4 py-8 sm:px-6 lg:px-8">
      {/* Profile Header */}
      <div className="card p-6 sm:p-8">
        <div className="flex flex-col gap-6 md:flex-row md:items-start md:justify-between">
          <div className="flex items-start gap-4">
            <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-teal-700 text-white">
              <User className="h-8 w-8" />
            </div>
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h1 className="text-2xl font-bold text-slate-900">{user?.fullName}</h1>
                <span className="rounded-full bg-teal-50 px-2.5 py-0.5 text-xs font-semibold text-teal-800">
                  {user?.role}
                </span>
              </div>
              <p className="mt-1 text-sm text-slate-600">
                {user?.email} · USN/ID: <span className="font-mono font-semibold">{user?.studentId}</span>
              </p>
              <p className="mt-0.5 text-sm text-slate-500">
                {user?.department} · Semester {user?.semester} · {user?.phoneNumber}
              </p>
              {user?.bio && <p className="mt-2 max-w-2xl text-sm text-slate-600">{user.bio}</p>}
            </div>
          </div>

          <button
            onClick={() => setEditing(!editing)}
            className="btn-secondary shrink-0"
          >
            <Edit3 className="h-4 w-4" />
            {editing ? 'Cancel Edit' : 'Edit Profile'}
          </button>
        </div>

        {editing && (
          <form onSubmit={handleSaveProfile} className="mt-6 grid gap-4 border-t border-slate-100 pt-6 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Full Name</label>
              <input
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                className="input-field"
                required
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Department</label>
              <input
                value={form.department}
                onChange={(e) => setForm({ ...form, department: e.target.value })}
                className="input-field"
                required
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Semester</label>
              <select
                value={form.semester}
                onChange={(e) => setForm({ ...form, semester: e.target.value })}
                className="input-field"
              >
                {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((s) => (
                  <option key={s} value={s}>
                    Sem {s}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Phone Number</label>
              <input
                value={form.phoneNumber}
                onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
                className="input-field"
                required
              />
            </div>
            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-semibold text-slate-700">Bio</label>
              <textarea
                rows={2}
                value={form.bio}
                onChange={(e) => setForm({ ...form, bio: e.target.value })}
                className="input-field"
              />
            </div>
            <div className="sm:col-span-2 flex justify-end">
              <button type="submit" disabled={saving} className="btn-primary">
                <Save className="h-4 w-4" />
                {saving ? 'Saving...' : 'Save Changes'}
              </button>
            </div>
          </form>
        )}
      </div>

      {/* Section Tabs */}
      <div className="flex flex-wrap gap-2">
        {tabs.map((t) => (
          <button
            key={t.id}
            onClick={() => setActiveTab(t.id)}
            className={`rounded-xl px-4 py-2 text-sm font-semibold transition ${
              activeTab === t.id
                ? 'bg-teal-700 text-white shadow-sm'
                : 'border border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {error && <ErrorAlert message={error} onRetry={loadSections} />}

      {loading ? (
        <LoadingSpinner label="Loading profile activity..." />
      ) : (
        <>
          {activeTab === 'listings' && (
            listings.length === 0 ? (
              <EmptyState
                title="No listings posted yet"
                description="Turn unused books or gear into extra pocket money."
                action={<Link to="/sell" className="btn-primary">Create Listing</Link>}
              />
            ) : (
              <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                {listings.map((p) => (
                  <ProductCard key={p.id} product={p} showWishlist={false} />
                ))}
              </div>
            )
          )}

          {activeTab === 'wishlist' && (
            wishlist.length === 0 ? (
              <EmptyState title="Wishlist is empty" description="Save products while browsing." />
            ) : (
              <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                {wishlist.map((w) => (
                  <ProductCard key={w.id} product={w.product} showWishlist={false} />
                ))}
              </div>
            )
          )}

          {activeTab === 'requests' && (
            <RequestTable requests={sentRequests} perspective="buyer" />
          )}

          {activeTab === 'sales' && (
            <RequestTable requests={receivedRequests} perspective="seller" />
          )}

          {activeTab === 'chats' && (
            conversations.length === 0 ? (
              <EmptyState title="No conversations yet" description="Message a seller from any product page." />
            ) : (
              <div className="card divide-y divide-slate-100">
                {conversations.map((c) => (
                  <Link
                    key={c.id}
                    to={`/chat?conversationId=${c.id}`}
                    className="flex items-center justify-between p-4 hover:bg-slate-50"
                  >
                    <div>
                      <p className="text-sm font-semibold text-slate-900">{c.otherStudentName}</p>
                      <p className="text-xs text-teal-700">{c.productTitle}</p>
                      {c.lastMessage && <p className="mt-1 text-xs text-slate-500">{c.lastMessage}</p>}
                    </div>
                    <span className="text-xs font-semibold text-teal-700">Open Chat →</span>
                  </Link>
                ))}
              </div>
            )
          )}

          {activeTab === 'transactions' && (
            transactions.length === 0 ? (
              <EmptyState title="No transactions yet" description="Completed or pending handovers will appear here." />
            ) : (
              <div className="card overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
                    <tr>
                      <th className="px-4 py-3">Product</th>
                      <th className="px-4 py-3">Buyer</th>
                      <th className="px-4 py-3">Seller</th>
                      <th className="px-4 py-3">Amount</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3">Date</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {transactions.map((tx) => (
                      <tr key={tx.id}>
                        <td className="px-4 py-3 font-medium text-slate-900">{tx.productTitle}</td>
                        <td className="px-4 py-3 text-slate-600">{tx.buyerName}</td>
                        <td className="px-4 py-3 text-slate-600">{tx.sellerName}</td>
                        <td className="px-4 py-3 font-semibold">{formatCurrency(tx.agreedPrice)}</td>
                        <td className="px-4 py-3"><StatusBadge status={tx.status} /></td>
                        <td className="px-4 py-3 text-slate-500">{formatDate(tx.createdAt)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}
        </>
      )}
    </div>
  );
}

function RequestTable({ requests, perspective }) {
  if (requests.length === 0) {
    return (
      <EmptyState
        title={perspective === 'buyer' ? 'No sent purchase requests' : 'No incoming sales requests'}
        description="Manage active requests and campus meetups from the Requests page."
        action={<Link to="/requests" className="btn-primary">Go to Requests</Link>}
      />
    );
  }
  return (
    <div className="card overflow-x-auto">
      <table className="w-full text-left text-sm">
        <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
          <tr>
            <th className="px-4 py-3">Product</th>
            <th className="px-4 py-3">{perspective === 'buyer' ? 'Seller' : 'Buyer'}</th>
            <th className="px-4 py-3">Price</th>
            <th className="px-4 py-3">Status</th>
            <th className="px-4 py-3">Date</th>
            <th className="px-4 py-3">Action</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {requests.map((r) => (
            <tr key={r.id}>
              <td className="px-4 py-3 font-medium text-slate-900">{r.productTitle}</td>
              <td className="px-4 py-3 text-slate-600">
                {perspective === 'buyer' ? r.sellerName : r.buyerName}
              </td>
              <td className="px-4 py-3 font-semibold">{formatCurrency(r.productPrice)}</td>
              <td className="px-4 py-3"><StatusBadge status={r.status} /></td>
              <td className="px-4 py-3 text-slate-500">{formatDate(r.createdAt)}</td>
              <td className="px-4 py-3">
                <Link to="/requests" className="text-xs font-semibold text-teal-700 hover:underline">
                  Manage →
                </Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
