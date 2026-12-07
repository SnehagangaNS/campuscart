import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Calendar, CheckCircle2, Clock, MapPin, XCircle } from 'lucide-react';
import {
  meetupService,
  purchaseRequestService,
  transactionService,
} from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { CAMPUS_MEETUP_SPOTS } from '../../utils/constants';
import { extractErrorMessage, formatCurrency, formatDate } from '../../utils/formatters';
import { EmptyState, ErrorAlert, LoadingSpinner, StatusBadge } from '../../components/common/UIPrimitives';

export default function PurchaseRequestsPage() {
  const { user } = useAuth();
  const { showToast } = useToast();

  const [tab, setTab] = useState('sent');
  const [sentRequests, setSentRequests] = useState([]);
  const [receivedRequests, setReceivedRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Meetup modal state
  const [meetupModalReq, setMeetupModalReq] = useState(null);
  const [meetupForm, setMeetupForm] = useState({
    location: CAMPUS_MEETUP_SPOTS[0],
    meetupDate: '',
    meetupTime: '16:30',
    notes: '',
  });

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [sent, received] = await Promise.all([
        purchaseRequestService.getAll('sent'),
        purchaseRequestService.getAll('received'),
      ]);
      setSentRequests(sent);
      setReceivedRequests(received);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleAction = async (actionFn, id, successMsg) => {
    try {
      await actionFn(id);
      showToast(successMsg);
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const openMeetupModal = (req) => {
    setMeetupModalReq(req);
    setMeetupForm({
      location: req.meetup?.location || CAMPUS_MEETUP_SPOTS[0],
      meetupDate: req.meetup?.meetupDate || new Date().toISOString().split('T')[0],
      meetupTime: req.meetup?.meetupTime ? req.meetup.meetupTime.slice(0, 5) : '16:30',
      notes: req.meetup?.notes || '',
    });
  };

  const handleSaveMeetup = async (e) => {
    e.preventDefault();
    try {
      await meetupService.propose({
        purchaseRequestId: meetupModalReq.id,
        location: meetupForm.location,
        meetupDate: meetupForm.meetupDate,
        meetupTime: meetupForm.meetupTime,
        notes: meetupForm.notes,
      });
      showToast('Campus meetup details saved!');
      setMeetupModalReq(null);
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const activeList = tab === 'sent' ? sentRequests : receivedRequests;

  return (
    <div className="mx-auto max-w-6xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Purchase Requests & Meetups</h1>
          <p className="text-sm text-slate-500">
            Track requests, arrange campus meetups, and confirm completed handovers.
          </p>
        </div>

        <div className="inline-flex rounded-xl border border-slate-200 bg-white p-1">
          <button
            onClick={() => setTab('sent')}
            className={`rounded-lg px-4 py-2 text-sm font-semibold transition ${
              tab === 'sent' ? 'bg-teal-700 text-white' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            Sent Requests ({sentRequests.length})
          </button>
          <button
            onClick={() => setTab('received')}
            className={`rounded-lg px-4 py-2 text-sm font-semibold transition ${
              tab === 'received' ? 'bg-teal-700 text-white' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            Incoming Requests ({receivedRequests.length})
          </button>
        </div>
      </div>

      {error && (
        <div className="mt-6">
          <ErrorAlert message={error} onRetry={loadAll} />
        </div>
      )}

      {loading ? (
        <LoadingSpinner label="Loading purchase requests..." />
      ) : activeList.length === 0 ? (
        <div className="mt-8">
          <EmptyState
            title={tab === 'sent' ? 'No purchase requests sent' : 'No incoming purchase requests'}
            description={
              tab === 'sent'
                ? 'Browse campus listings and send a purchase request when you find what you need.'
                : 'When fellow students request to buy your items, they will appear here.'
            }
            action={
              <Link to="/browse" className="btn-primary">
                Browse Listings
              </Link>
            }
          />
        </div>
      ) : (
        <div className="mt-6 space-y-4">
          {activeList.map((req) => {
            const isBuyer = req.buyerId === user?.id;
            const tx = req.transaction;
            const meetup = req.meetup;

            return (
              <div key={req.id} className="card p-5 sm:p-6">
                <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <StatusBadge status={req.status} />
                      <span className="text-xs text-slate-400">
                        Requested on {formatDate(req.createdAt)}
                      </span>
                    </div>
                    <Link
                      to={`/products/${req.productId}`}
                      className="mt-2 block text-lg font-bold text-slate-900 hover:text-teal-700"
                    >
                      {req.productTitle} — {formatCurrency(req.productPrice)}
                    </Link>
                    <p className="mt-1 text-sm text-slate-600">
                      {isBuyer ? (
                        <>
                          Seller: <span className="font-semibold">{req.sellerName}</span> (
                          {req.sellerDepartment})
                          {req.sellerPhone && (
                            <span className="ml-2 text-teal-700 font-medium">
                              · {req.sellerPhone}
                            </span>
                          )}
                        </>
                      ) : (
                        <>
                          Buyer: <span className="font-semibold">{req.buyerName}</span> (
                          {req.buyerDepartment})
                          {req.buyerPhone && (
                            <span className="ml-2 text-teal-700 font-medium">
                              · {req.buyerPhone}
                            </span>
                          )}
                        </>
                      )}
                    </p>
                    {req.buyerNote && (
                      <p className="mt-2 rounded-lg bg-stone-50 px-3 py-2 text-xs text-slate-600">
                        Buyer note: “{req.buyerNote}”
                      </p>
                    )}
                    {req.sellerResponseNote && (
                      <p className="mt-1.5 rounded-lg bg-slate-50 px-3 py-2 text-xs text-slate-600">
                        Seller note: “{req.sellerResponseNote}”
                      </p>
                    )}
                  </div>

                  {/* Request State Actions */}
                  <div className="flex flex-wrap gap-2">
                    {!isBuyer && req.status === 'REQUESTED' && (
                      <>
                        <button
                          onClick={() =>
                            handleAction(
                              (id) => purchaseRequestService.accept(id, 'Accepted! Let us arrange a campus meetup.'),
                              req.id,
                              'Request accepted and product reserved!'
                            )
                          }
                          className="btn-primary py-2"
                        >
                          <CheckCircle2 className="h-4 w-4" />
                          Accept
                        </button>
                        <button
                          onClick={() =>
                            handleAction(
                              (id) => purchaseRequestService.reject(id, 'Unavailable at this time.'),
                              req.id,
                              'Request rejected.'
                            )
                          }
                          className="btn-secondary py-2 text-red-600 hover:bg-red-50"
                        >
                          <XCircle className="h-4 w-4" />
                          Reject
                        </button>
                      </>
                    )}

                    {(req.status === 'REQUESTED' && isBuyer) || req.status === 'ACCEPTED' ? (
                      <button
                        onClick={() =>
                          handleAction(
                            (id) => purchaseRequestService.cancel(id, 'Cancelled by user.'),
                            req.id,
                            'Purchase request cancelled.'
                          )
                        }
                        className="btn-secondary py-2"
                      >
                        Cancel Request
                      </button>
                    ) : null}
                  </div>
                </div>

                {/* Campus Meetup & Transaction Confirmation (visible when ACCEPTED or COMPLETED) */}
                {(req.status === 'ACCEPTED' || req.status === 'COMPLETED') && (
                  <div className="mt-5 grid gap-4 border-t border-slate-100 pt-5 md:grid-cols-2">
                    {/* Meetup Box */}
                    <div className="rounded-xl border border-slate-200 bg-stone-50 p-4">
                      <div className="flex items-center justify-between">
                        <h3 className="text-xs font-bold uppercase tracking-wider text-slate-600">
                          Campus Meetup
                        </h3>
                        {meetup && <StatusBadge status={meetup.status} />}
                      </div>

                      {meetup ? (
                        <div className="mt-3 space-y-1.5 text-sm text-slate-700">
                          <p className="flex items-center gap-2 font-medium">
                            <MapPin className="h-4 w-4 text-teal-700" />
                            {meetup.location}
                          </p>
                          <p className="flex items-center gap-2 text-xs text-slate-600">
                            <Calendar className="h-3.5 w-3.5 text-slate-400" />
                            {meetup.meetupDate}
                            <Clock className="ml-2 h-3.5 w-3.5 text-slate-400" />
                            {meetup.meetupTime?.slice(0, 5)}
                          </p>
                          {meetup.notes && (
                            <p className="text-xs text-slate-500">Notes: {meetup.notes}</p>
                          )}
                          <p className="pt-1 text-xs text-slate-500">
                            Buyer confirmed: {meetup.buyerConfirmed ? 'Yes' : 'Pending'} · Seller
                            confirmed: {meetup.sellerConfirmed ? 'Yes' : 'Pending'}
                          </p>
                        </div>
                      ) : (
                        <p className="mt-2 text-xs text-slate-500">
                          No meetup proposed yet. Suggest a public campus location and time.
                        </p>
                      )}

                      {req.status === 'ACCEPTED' && (
                        <div className="mt-3 flex flex-wrap gap-2">
                          <button
                            onClick={() => openMeetupModal(req)}
                            className="btn-secondary py-1.5 text-xs"
                          >
                            {meetup ? 'Reschedule Meetup' : 'Propose Meetup'}
                          </button>
                          {meetup && meetup.status !== 'CONFIRMED' && (
                            <button
                              onClick={() =>
                                handleAction(
                                  meetupService.confirm,
                                  meetup.id,
                                  'Meetup confirmed!'
                                )
                              }
                              className="btn-primary py-1.5 text-xs"
                            >
                              Confirm Meetup
                            </button>
                          )}
                        </div>
                      )}
                    </div>

                    {/* Transaction Handover Confirmation Box */}
                    {tx && (
                      <div className="rounded-xl border border-slate-200 bg-stone-50 p-4">
                        <div className="flex items-center justify-between">
                          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-600">
                            Handover & Completion
                          </h3>
                          <StatusBadge status={tx.status} />
                        </div>
                        <p className="mt-2 text-xs text-slate-600">
                          Direct payment via Cash or UPI on campus:{' '}
                          <span className="font-bold text-slate-900">
                            {formatCurrency(tx.agreedPrice)}
                          </span>
                        </p>
                        <p className="mt-1.5 text-xs text-slate-500">
                          Buyer confirmed: {tx.buyerConfirmed ? 'Yes' : 'No'} · Seller confirmed:{' '}
                          {tx.sellerConfirmed ? 'Yes' : 'No'}
                        </p>

                        {tx.status === 'PENDING_CONFIRMATION' && (
                          <button
                            onClick={() =>
                              handleAction(
                                transactionService.confirm,
                                tx.id,
                                'Exchange completion recorded!'
                              )
                            }
                            disabled={(isBuyer && tx.buyerConfirmed) || (!isBuyer && tx.sellerConfirmed)}
                            className="btn-primary mt-3 py-1.5 text-xs"
                          >
                            {(isBuyer && tx.buyerConfirmed) || (!isBuyer && tx.sellerConfirmed)
                              ? 'Waiting for Other Party'
                              : 'Confirm Exchange Completed'}
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}

      {/* Meetup Modal */}
      {meetupModalReq && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="card w-full max-w-md p-6">
            <h3 className="text-lg font-bold text-slate-900">Arrange Campus Meetup</h3>
            <p className="mt-1 text-xs text-slate-500">{meetupModalReq.productTitle}</p>

            <form onSubmit={handleSaveMeetup} className="mt-4 space-y-4">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Campus Meeting Location
                </label>
                <input
                  list="campus-spots"
                  value={meetupForm.location}
                  onChange={(e) => setMeetupForm({ ...meetupForm, location: e.target.value })}
                  className="input-field"
                  required
                />
                <datalist id="campus-spots">
                  {CAMPUS_MEETUP_SPOTS.map((spot) => (
                    <option key={spot} value={spot} />
                  ))}
                </datalist>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-700">Date</label>
                  <input
                    type="date"
                    value={meetupForm.meetupDate}
                    onChange={(e) => setMeetupForm({ ...meetupForm, meetupDate: e.target.value })}
                    className="input-field"
                    required
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-semibold text-slate-700">Time</label>
                  <input
                    type="time"
                    value={meetupForm.meetupTime}
                    onChange={(e) => setMeetupForm({ ...meetupForm, meetupTime: e.target.value })}
                    className="input-field"
                    required
                  />
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">
                  Additional Message
                </label>
                <textarea
                  rows={2}
                  value={meetupForm.notes}
                  onChange={(e) => setMeetupForm({ ...meetupForm, notes: e.target.value })}
                  placeholder="e.g., Will wear a blue jacket near the library steps"
                  className="input-field"
                />
              </div>

              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setMeetupModalReq(null)}
                  className="btn-secondary"
                >
                  Cancel
                </button>
                <button type="submit" className="btn-primary">
                  Save Meetup
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
