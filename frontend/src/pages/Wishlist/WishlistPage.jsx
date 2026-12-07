import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { wishlistService } from '../../services/campusCartServices';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage } from '../../utils/formatters';
import ProductCard from '../../components/ProductCard/ProductCard';
import { EmptyState, ErrorAlert, LoadingSpinner } from '../../components/common/UIPrimitives';

export default function WishlistPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadWishlist = () => {
    setLoading(true);
    wishlistService
      .getAll()
      .then(setItems)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadWishlist();
  }, []);

  const handleRemove = async (product) => {
    try {
      await wishlistService.remove(product.id);
      setItems((prev) => prev.filter((item) => item.product.id !== product.id));
      showToast('Removed from wishlist');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading your saved items..." />;

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Wishlist</h1>
          <p className="text-sm text-slate-500">
            {items.length} saved {items.length === 1 ? 'item' : 'items'}
          </p>
        </div>
        <Link to="/browse" className="btn-secondary">
          Browse More
        </Link>
      </div>

      {error && (
        <div className="mt-6">
          <ErrorAlert message={error} onRetry={loadWishlist} />
        </div>
      )}

      {items.length === 0 ? (
        <div className="mt-8">
          <EmptyState
            title="Your wishlist is empty"
            description="Save textbooks, electronics, or cycles you are interested in to keep track of them."
            action={
              <Link to="/browse" className="btn-primary">
                Explore Marketplace
              </Link>
            }
          />
        </div>
      ) : (
        <div className="mt-6 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {items.map((item) => (
            <ProductCard
              key={item.id}
              product={item.product}
              onToggleWishlist={handleRemove}
            />
          ))}
        </div>
      )}
    </div>
  );
}
