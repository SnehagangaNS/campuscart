import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { PlusCircle } from 'lucide-react';
import { categoryService, productService, wishlistService } from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage } from '../../utils/formatters';
import SearchBar from '../../components/SearchBar/SearchBar';
import CategoryCard from '../../components/CategoryCard/CategoryCard';
import ProductCard from '../../components/ProductCard/ProductCard';
import { EmptyState, ErrorAlert, LoadingSpinner } from '../../components/common/UIPrimitives';

export default function HomePage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [searchTerm, setSearchTerm] = useState('');
  const [categories, setCategories] = useState([]);
  const [featured, setFeatured] = useState([]);
  const [recent, setRecent] = useState([]);
  const [recommended, setRecommended] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [cats, feat, rec, recom] = await Promise.all([
        categoryService.getAll(),
        productService.getFeatured(),
        productService.getRecent(),
        productService.getRecommended(),
      ]);
      setCategories(cats);
      setFeatured(feat);
      setRecent(rec);
      setRecommended(recom);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSearch = (query) => {
    navigate(`/browse?keyword=${encodeURIComponent(query || '')}`);
  };

  const handleToggleWishlist = async (product) => {
    try {
      if (product.inWishlist) {
        await wishlistService.remove(product.id);
        showToast('Removed from wishlist');
      } else {
        await wishlistService.add(product.id);
        showToast('Saved to wishlist');
      }
      const toggleInList = (list) =>
        list.map((p) => (p.id === product.id ? { ...p, inWishlist: !p.inWishlist } : p));
      setFeatured(toggleInList);
      setRecent(toggleInList);
      setRecommended(toggleInList);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="mx-auto max-w-7xl space-y-12 px-4 py-8 sm:px-6 lg:px-8">
      {/* Personalized Greeting & Search */}
      <section className="rounded-3xl border border-slate-200 bg-white p-6 sm:p-8 shadow-sm">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-slate-900 sm:text-3xl">
              Welcome back, {user?.fullName?.split(' ')[0]}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              {user?.department} · Semester {user?.semester}
            </p>
          </div>
          <div className="flex flex-col gap-3 sm:flex-row sm:items-center lg:w-1/2">
            <SearchBar
              value={searchTerm}
              onChange={setSearchTerm}
              onSubmit={handleSearch}
              className="flex-1"
            />
            <Link to="/sell" className="btn-primary shrink-0">
              <PlusCircle className="h-4 w-4" />
              Sell Item
            </Link>
          </div>
        </div>
      </section>

      {error && <ErrorAlert message={error} onRetry={loadData} />}

      {loading ? (
        <LoadingSpinner label="Loading campus marketplace..." />
      ) : (
        <>
          {/* Category Navigation */}
          <section>
            <div className="flex items-center justify-between">
              <h2 className="text-xl font-bold text-slate-900">Browse by Category</h2>
              <Link to="/browse" className="text-sm font-semibold text-teal-700 hover:text-teal-800">
                All products →
              </Link>
            </div>
            <div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
              {categories.map((cat) => (
                <CategoryCard key={cat.id} category={cat} />
              ))}
            </div>
          </section>

          {/* Featured Products */}
          <section>
            <h2 className="text-xl font-bold text-slate-900">Featured on Campus</h2>
            {featured.length === 0 ? (
              <div className="mt-4">
                <EmptyState
                  title="No products listed yet"
                  description="Start by listing a textbook, calculator, or hostel essential for your campus."
                  action={
                    <Link to="/sell" className="btn-primary">
                      Create First Listing
                    </Link>
                  }
                />
              </div>
            ) : (
              <div className="mt-4 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                {featured.slice(0, 4).map((p) => (
                  <ProductCard key={p.id} product={p} onToggleWishlist={handleToggleWishlist} />
                ))}
              </div>
            )}
          </section>

          {/* Recently Added */}
          {recent.length > 0 && (
            <section>
              <div className="flex items-center justify-between">
                <h2 className="text-xl font-bold text-slate-900">Recently Added</h2>
                <Link to="/browse?sort=newest" className="text-sm font-semibold text-teal-700">
                  See more →
                </Link>
              </div>
              <div className="mt-4 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                {recent.slice(0, 4).map((p) => (
                  <ProductCard key={p.id} product={p} onToggleWishlist={handleToggleWishlist} />
                ))}
              </div>
            </section>
          )}

          {/* Recommended */}
          {recommended.length > 0 && (
            <section>
              <h2 className="text-xl font-bold text-slate-900">Recommended for You</h2>
              <div className="mt-4 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                {recommended.slice(0, 4).map((p) => (
                  <ProductCard key={p.id} product={p} onToggleWishlist={handleToggleWishlist} />
                ))}
              </div>
            </section>
          )}
        </>
      )}
    </div>
  );
}
