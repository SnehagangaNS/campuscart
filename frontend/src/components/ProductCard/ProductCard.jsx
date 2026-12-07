import { Link } from 'react-router-dom';
import { Heart, MapPin, Tag } from 'lucide-react';
import { formatCondition, formatCurrency, resolveImageUrl } from '../../utils/formatters';
import { StatusBadge } from '../common/UIPrimitives';

export default function ProductCard({ product, onToggleWishlist, showWishlist = true }) {
  const imgUrl = resolveImageUrl(product.primaryImageUrl);
  const discount =
    product.originalPrice && Number(product.originalPrice) > Number(product.price)
      ? Math.round(((Number(product.originalPrice) - Number(product.price)) / Number(product.originalPrice)) * 100)
      : null;

  return (
    <div className="card group flex flex-col overflow-hidden transition hover:-translate-y-0.5 hover:shadow-md">
      <div className="relative aspect-[4/3] w-full overflow-hidden bg-slate-100">
        <Link to={`/products/${product.id}`} className="block h-full w-full">
          {imgUrl ? (
            <img
              src={imgUrl}
              alt={product.title}
              className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-slate-400">
              <Tag className="h-8 w-8" />
            </div>
          )}
        </Link>

        <div className="absolute left-3 top-3 flex items-center gap-1.5">
          <span className="rounded-lg bg-white/95 px-2.5 py-1 text-xs font-semibold text-slate-700 shadow-sm backdrop-blur-sm">
            {formatCondition(product.condition)}
          </span>
          {product.status !== 'AVAILABLE' && <StatusBadge status={product.status} />}
        </div>

        {showWishlist && onToggleWishlist && (
          <button
            type="button"
            onClick={(e) => {
              e.preventDefault();
              onToggleWishlist(product);
            }}
            className={`absolute right-3 top-3 flex h-9 w-9 items-center justify-center rounded-full shadow-sm transition ${
              product.inWishlist
                ? 'bg-rose-500 text-white hover:bg-rose-600'
                : 'bg-white/95 text-slate-600 hover:text-rose-500'
            }`}
            aria-label={product.inWishlist ? 'Remove from wishlist' : 'Add to wishlist'}
          >
            <Heart className={`h-4 w-4 ${product.inWishlist ? 'fill-current' : ''}`} />
          </button>
        )}
      </div>

      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-center justify-between gap-2 text-xs text-slate-500">
          <span className="font-medium text-teal-700">{product.categoryName}</span>
          {discount && (
            <span className="rounded bg-emerald-50 px-1.5 py-0.5 font-semibold text-emerald-700">
              {discount}% off
            </span>
          )}
        </div>

        <Link
          to={`/products/${product.id}`}
          className="mt-1.5 line-clamp-2 text-sm font-semibold text-slate-900 hover:text-teal-700"
        >
          {product.title}
        </Link>

        <div className="mt-2 flex items-baseline gap-2">
          <span className="text-lg font-bold text-slate-900">{formatCurrency(product.price)}</span>
          {product.originalPrice && Number(product.originalPrice) > Number(product.price) && (
            <span className="text-xs text-slate-400 line-through">
              {formatCurrency(product.originalPrice)}
            </span>
          )}
        </div>

        <div className="mt-auto pt-3 flex items-center justify-between border-t border-slate-100 text-xs text-slate-500">
          <span className="flex items-center gap-1 truncate">
            <MapPin className="h-3.5 w-3.5 shrink-0 text-slate-400" />
            <span className="truncate">{product.sellerName}</span>
          </span>
          <Link
            to={`/products/${product.id}`}
            className="shrink-0 font-semibold text-teal-700 hover:text-teal-800"
          >
            View Details →
          </Link>
        </div>
      </div>
    </div>
  );
}
