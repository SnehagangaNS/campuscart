import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, SlidersHorizontal } from 'lucide-react';
import { categoryService, productService, wishlistService } from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { useDebounce } from '../../hooks/useDebounce';
import { PRODUCT_CONDITIONS, SORT_OPTIONS } from '../../utils/constants';
import { extractErrorMessage } from '../../utils/formatters';
import SearchBar from '../../components/SearchBar/SearchBar';
import ProductCard from '../../components/ProductCard/ProductCard';
import { EmptyState, ErrorAlert, LoadingSpinner } from '../../components/common/UIPrimitives';

export default function BrowseProductsPage() {
  const { isAuthenticated } = useAuth();
  const { showToast } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();

  const [keyword, setKeyword] = useState(searchParams.get('keyword') || '');
  const [categoryId, setCategoryId] = useState(searchParams.get('categoryId') || '');
  const [minPrice, setMinPrice] = useState(searchParams.get('minPrice') || '');
  const [maxPrice, setMaxPrice] = useState(searchParams.get('maxPrice') || '');
  const [condition, setCondition] = useState(searchParams.get('condition') || '');
  const [sort, setSort] = useState(searchParams.get('sort') || 'newest');
  const [page, setPage] = useState(Number(searchParams.get('page') || 0));

  const debouncedKeyword = useDebounce(keyword, 300);

  const [categories, setCategories] = useState([]);
  const [data, setData] = useState({ content: [], totalElements: 0, totalPages: 0, page: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    categoryService.getAll().then(setCategories).catch(() => {});
  }, []);

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = {
        page,
        size: 12,
        sort,
      };
      if (debouncedKeyword.trim()) params.keyword = debouncedKeyword.trim();
      if (categoryId) params.categoryId = categoryId;
      if (minPrice) params.minPrice = minPrice;
      if (maxPrice) params.maxPrice = maxPrice;
      if (condition) params.condition = condition;

      const res = await productService.search(params);
      setData(res);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [debouncedKeyword, categoryId, minPrice, maxPrice, condition, sort, page]);

  useEffect(() => {
    fetchProducts();
  }, [fetchProducts]);

  const clearFilters = () => {
    setKeyword('');
    setCategoryId('');
    setMinPrice('');
    setMaxPrice('');
    setCondition('');
    setSort('newest');
    setPage(0);
    setSearchParams({});
  };

  const handleToggleWishlist = async (product) => {
    if (!isAuthenticated) {
      showToast('Please login to save items to your wishlist.', 'error');
      return;
    }
    try {
      if (product.inWishlist) {
        await wishlistService.remove(product.id);
        showToast('Removed from wishlist');
      } else {
        await wishlistService.add(product.id);
        showToast('Added to wishlist');
      }
      setData((prev) => ({
        ...prev,
        content: prev.content.map((p) =>
          p.id === product.id ? { ...p, inWishlist: !p.inWishlist } : p
        ),
      }));
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Browse Campus Listings</h1>
          <p className="text-sm text-slate-500">
            {data.totalElements} {data.totalElements === 1 ? 'item' : 'items'} available
          </p>
        </div>
        <SearchBar
          value={keyword}
          onChange={(v) => {
            setKeyword(v);
            setPage(0);
          }}
          className="w-full sm:w-80"
        />
      </div>

      {/* Filters */}
      <div className="card mt-6 p-4">
        <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-500">
          <SlidersHorizontal className="h-4 w-4 text-teal-700" />
          Filter & Sort
        </div>
        <div className="mt-3 grid gap-3 sm:grid-cols-2 lg:grid-cols-6">
          <select
            value={categoryId}
            onChange={(e) => {
              setCategoryId(e.target.value);
              setPage(0);
            }}
            className="input-field"
            aria-label="Filter by category"
          >
            <option value="">All Categories</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name} ({c.productCount})
              </option>
            ))}
          </select>

          <select
            value={condition}
            onChange={(e) => {
              setCondition(e.target.value);
              setPage(0);
            }}
            className="input-field"
            aria-label="Filter by condition"
          >
            <option value="">All Conditions</option>
            {PRODUCT_CONDITIONS.map((c) => (
              <option key={c.value} value={c.value}>
                {c.label}
              </option>
            ))}
          </select>

          <input
            type="number"
            min="0"
            value={minPrice}
            onChange={(e) => {
              setMinPrice(e.target.value);
              setPage(0);
            }}
            placeholder="Min Price (₹)"
            className="input-field"
          />

          <input
            type="number"
            min="0"
            value={maxPrice}
            onChange={(e) => {
              setMaxPrice(e.target.value);
              setPage(0);
            }}
            placeholder="Max Price (₹)"
            className="input-field"
          />

          <select
            value={sort}
            onChange={(e) => {
              setSort(e.target.value);
              setPage(0);
            }}
            className="input-field"
            aria-label="Sort products"
          >
            {SORT_OPTIONS.map((opt) => (
              <option key={opt.value} value={opt.value}>
                {opt.label}
              </option>
            ))}
          </select>

          <button onClick={clearFilters} className="btn-secondary">
            Reset Filters
          </button>
        </div>
      </div>

      {error && (
        <div className="mt-6">
          <ErrorAlert message={error} onRetry={fetchProducts} />
        </div>
      )}

      {loading ? (
        <LoadingSpinner label="Searching campus products..." />
      ) : error ? null : data.content.length === 0 ? (
        <div className="mt-8">
          <EmptyState
            title="No matching products found"
            description="Try adjusting your search keywords, category, or price range."
            action={
              <button onClick={clearFilters} className="btn-primary">
                Clear All Filters
              </button>
            }
          />
        </div>
      ) : (
        <>
          <div className="mt-6 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {data.content.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                onToggleWishlist={handleToggleWishlist}
              />
            ))}
          </div>

          {data.totalPages > 1 && (
            <div className="mt-8 flex items-center justify-center gap-3">
              <button
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={page === 0}
                className="btn-secondary py-2"
              >
                <ChevronLeft className="h-4 w-4" />
                Previous
              </button>
              <span className="text-sm font-medium text-slate-600">
                Page {page + 1} of {data.totalPages}
              </span>
              <button
                onClick={() => setPage((p) => p + 1)}
                disabled={data.last}
                className="btn-secondary py-2"
              >
                Next
                <ChevronRight className="h-4 w-4" />
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
