import { Link } from 'react-router-dom';
import {
  Armchair,
  Bike,
  BookOpen,
  FlaskConical,
  Laptop,
  Package,
  PencilRuler,
  Shirt,
  Trophy,
  Utensils,
} from 'lucide-react';

const ICON_MAP = {
  BookOpen,
  Laptop,
  Bike,
  Armchair,
  Utensils,
  Trophy,
  Shirt,
  PencilRuler,
  FlaskConical,
  Package,
};

export default function CategoryCard({ category }) {
  const Icon = ICON_MAP[category.iconName] || Package;

  return (
    <Link
      to={`/browse?categoryId=${category.id}`}
      className="card group flex items-center gap-3.5 p-4 transition hover:-translate-y-0.5 hover:border-teal-300 hover:shadow-md"
    >
      <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-teal-50 text-teal-700 transition group-hover:bg-teal-700 group-hover:text-white">
        <Icon className="h-5 w-5" />
      </div>
      <div className="min-w-0 flex-1">
        <p className="truncate text-sm font-semibold text-slate-900">{category.name}</p>
        <p className="text-xs text-slate-500">
          {category.productCount} {category.productCount === 1 ? 'listing' : 'listings'}
        </p>
      </div>
    </Link>
  );
}
