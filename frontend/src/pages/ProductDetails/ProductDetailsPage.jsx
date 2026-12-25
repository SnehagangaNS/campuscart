import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Calendar,
  CheckCircle2,
  Edit3,
  Flag,
  Heart,
  MessageSquare,
  ShoppingBag,
  Trash2,
  User,
} from 'lucide-react';
import {
  chatService,
  productService,
  purchaseRequestService,
  reportService,
  wishlistService,
} from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import {
  extractErrorMessage,
  formatCondition,
  formatCurrency,
  formatDate,
  resolveImageUrl,
} from '../../utils/formatters';
import { ErrorAlert, LoadingSpinner, StatusBadge } from '../../components/common/UIPrimitives';

export default function ProductDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  const { showToast } = useToast();

  const [product, setProduct] = useState(null);
  const [selectedImage, setSelectedImage] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [buyerNote, setBuyerNote] = useState('');
  const [submittingRequest, setSubmittingRequest] = useState(false);

  const [showReportModal, setShowReportModal] = useState(false);
  const [reportReason, setReportReason] = useState('Inappropriate or misleading listing');
  const [reportDetails, setReportDetails] = useState('');

  useEffect(() => {
    setLoading(true);
    productService
      .getById(id)
      .then((res) => {
        setProduct(res);
        setSelectedImage(res.primaryImageUrl || res.images?.[0]?.imageUrl || '');
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <LoadingSpinner label="Loading product details..." />;
  if (error) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-12">
        <ErrorAlert message={error} />
        <Link to="/browse" className="btn-secondary mt-4">
          Back to Browse
        </Link>
      </div>
    );
  }
  if (!product) return null;

  const isOwner = isAuthenticated && user?.id === product.sellerId;

  const handleWishlist = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      if (product.inWishlist) {
        await wishlistService.remove(product.id);
        setProduct((p) => ({ ...p, inWishlist: false }));
        showToast('Removed from wishlist');
      } else {
        await wishlistService.add(product.id);
        setProduct((p) => ({ ...p, inWishlist: true }));
        showToast('Saved to wishlist');
      }
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleContactSeller = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      const conv = await chatService.startOrGet({
        productId: product.id,
        initialMessage: `Hi ${product.sellerName.split(' ')[0]}, I'm interested in "${product.title}". Is it still available?`,
      });
      navigate(`/chat?conversationId=${conv.id}`);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handlePurchaseRequest = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    setSubmittingRequest(true);
    try {
      await purchaseRequestService.create({
        productId: product.id,
        buyerNote: buyerNote.trim() || undefined,
      });
      showToast(
        product.status === 'RESERVED'
          ? 'You have joined the waiting queue!'
          : 'Purchase request sent to the seller!'
      );
      navigate('/requests');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSubmittingRequest(false);
    }
  };

  const handleMarkSold = async () => {
    try {
      const updated = await productService.markSold(product.id);
      setProduct(updated);
      showToast('Listing marked as Sold.');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to remove this listing?')) return;
    try {
      await productService.remove(product.id);
      showToast('Listing deleted.');
      navigate('/profile');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleSubmitReport = async (e) => {
    e.preventDefault();
    try {
      await reportService.submit({
        productId: product.id,
        reason: reportReason,
        details: reportDetails,
      });
      showToast('Report submitted for admin review.');
      setShowReportModal(false);
      setReportDetails('');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="mx-auto max-w-6xl px-4 py-8 sm:px-6 lg:px-8">
      <Link
        to="/browse"
        className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-teal-700"
      >
        <ArrowLeft className="h-4 w-4" />
        Back to listings
      </Link>

      <div className="mt-6 grid gap-8 lg:grid-cols-12">
        {/* Image Gallery */}
        <div className="lg:col-span-7 space-y-3">
          <div className="card aspect-[4/3] overflow-hidden bg-slate-100">
            {selectedImage ? (
              <img
                src={resolveImageUrl(selectedImage)}
                alt={product.title}
                className="h-full w-full object-contain bg-white"
              />
            ) : (
              <div className="flex h-full items-center justify-center text-slate-400">
                No image available
              </div>
            )}
          </div>

          {product.images?.length > 1 && (
            <div className="flex gap-3 overflow-x-auto pb-1">
              {product.images.map((img) => (
                <button
                  key={img.id}
                  onClick={() => setSelectedImage(img.imageUrl)}
                  className={`h-20 w-24 shrink-0 overflow-hidden rounded-xl border-2 transition ${
                    selectedImage === img.imageUrl ? 'border-teal-700' : 'border-slate-200'
                  }`}
                >
                  <img
                    src={resolveImageUrl(img.imageUrl)}
                    alt="Thumbnail"
                    className="h-full w-full object-cover"
                  />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Details & Actions */}
        <div className="lg:col-span-5 space-y-6">
          <div className="card p-6 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="rounded-lg bg-teal-50 px-2.5 py-1 text-xs font-semibold text-teal-800">
                {product.categoryName}
              </span>
              <StatusBadge status={product.status} />
            </div>

            <h1 className="text-2xl font-bold text-slate-900">{product.title}</h1>

            <div className="flex items-baseline gap-3">
              <span className="text-3xl font-extrabold text-slate-900">
                {formatCurrency(product.price)}
              </span>
              {product.originalPrice && Number(product.originalPrice) > Number(product.price) && (
                <span className="text-base text-slate-400 line-through">
                  {formatCurrency(product.originalPrice)}
                </span>
              )}
            </div>

            <div className="grid grid-cols-2 gap-3 rounded-xl bg-stone-50 p-3.5 text-xs">
              <div>
                <p className="text-slate-500">Condition</p>
                <p className="mt-0.5 font-semibold text-slate-900">
                  {formatCondition(product.condition)}
                </p>
              </div>
              <div>
                <p className="text-slate-500">Listed On</p>
                <p className="mt-0.5 flex items-center gap-1 font-semibold text-slate-900">
                  <Calendar className="h-3.5 w-3.5 text-slate-400" />
                  {formatDate(product.createdAt)}
                </p>
              </div>
            </div>

            <div>
              <h2 className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                Description
              </h2>
              <p className="mt-1.5 whitespace-pre-line text-sm leading-relaxed text-slate-700">
                {product.description}
              </p>
            </div>

            {/* Seller Card */}
            <div className="rounded-xl border border-slate-200 p-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-full bg-teal-100 text-teal-800">
                  <User className="h-5 w-5" />
                </div>
                <div>
                  <p className="text-sm font-semibold text-slate-900">{product.sellerName}</p>
                  <p className="text-xs text-slate-500">
                    {product.sellerDepartment} · Semester {product.sellerSemester}
                  </p>
                </div>
              </div>
            </div>

            {/* Action Buttons */}
            {isOwner ? (
              <div className="space-y-2.5 pt-2">
                <div className="grid grid-cols-2 gap-2.5">
                  <Link to={`/sell/${product.id}`} className="btn-secondary">
                    <Edit3 className="h-4 w-4" />
                    Edit Listing
                  </Link>
                  <button onClick={handleDelete} className="btn-secondary text-red-600 hover:bg-red-50">
                    <Trash2 className="h-4 w-4" />
                    Delete
                  </button>
                </div>
                {product.status !== 'SOLD' && (
                  <button onClick={handleMarkSold} className="btn-primary w-full">
                    <CheckCircle2 className="h-4 w-4" />
                    Mark as Sold
                  </button>
                )}
              </div>
            ) : (
              <div className="space-y-3 pt-2">
                {(product.status === 'AVAILABLE' || product.status === 'RESERVED') && (
                  <>
                    {product.status === 'RESERVED' && (
                      <p className="rounded-xl border border-amber-200 bg-amber-50 px-3.5 py-2.5 text-xs text-amber-800">
                        This product is currently reserved for another buyer. You can still join the
                        waiting queue. If the current reservation is cancelled or expires, you may
                        get your turn.
                      </p>
                    )}
                    <textarea
                      rows={2}
                      value={buyerNote}
                      onChange={(e) => setBuyerNote(e.target.value)}
                      placeholder="Optional note to seller (e.g., preferred campus meetup time)..."
                      className="input-field"
                    />
                    <button
                      onClick={handlePurchaseRequest}
                      disabled={submittingRequest}
                      className="btn-primary w-full py-3"
                    >
                      <ShoppingBag className="h-4 w-4" />
                      {submittingRequest
                        ? product.status === 'RESERVED'
                          ? 'Joining Queue...'
                          : 'Sending Request...'
                        : product.status === 'RESERVED'
                          ? 'Request Product / Join Queue'
                          : 'Send Purchase Request'}
                    </button>
                  </>
                )}

                <div className="grid grid-cols-2 gap-2.5">
                  <button onClick={handleContactSeller} className="btn-secondary">
                    <MessageSquare className="h-4 w-4" />
                    Contact Seller
                  </button>
                  <button onClick={handleWishlist} className="btn-secondary">
                    <Heart
                      className={`h-4 w-4 ${product.inWishlist ? 'fill-rose-500 text-rose-500' : ''}`}
                    />
                    {product.inWishlist ? 'Wishlisted' : 'Add to Wishlist'}
                  </button>
                </div>

                {isAuthenticated && (
                  <button
                    onClick={() => setShowReportModal(true)}
                    className="flex w-full items-center justify-center gap-1.5 pt-1 text-xs font-medium text-slate-500 hover:text-red-600"
                  >
                    <Flag className="h-3.5 w-3.5" />
                    Report inappropriate listing
                  </button>
                )}
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Report Modal */}
      {showReportModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="card w-full max-w-md p-6">
            <h3 className="text-lg font-bold text-slate-900">Report Listing</h3>
            <p className="mt-1 text-xs text-slate-500">
              Flag listings that violate campus marketplace guidelines.
            </p>
            <form onSubmit={handleSubmitReport} className="mt-4 space-y-4">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Reason</label>
                <select
                  value={reportReason}
                  onChange={(e) => setReportReason(e.target.value)}
                  className="input-field"
                >
                  <option>Inappropriate or misleading listing</option>
                  <option>Prohibited item on campus</option>
                  <option>Suspected spam or duplicate</option>
                  <option>Unresponsive or suspicious seller</option>
                </select>
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Details</label>
                <textarea
                  rows={3}
                  value={reportDetails}
                  onChange={(e) => setReportDetails(e.target.value)}
                  placeholder="Provide any helpful context for campus admins..."
                  className="input-field"
                />
              </div>
              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowReportModal(false)}
                  className="btn-secondary"
                >
                  Cancel
                </button>
                <button type="submit" className="btn-primary bg-red-600 hover:bg-red-700">
                  Submit Report
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
