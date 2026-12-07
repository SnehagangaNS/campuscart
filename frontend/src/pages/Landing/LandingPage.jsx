import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  CheckCircle2,
  Handshake,
  MessageSquare,
  Search,
  ShieldCheck,
  Sparkles,
  Tag,
} from 'lucide-react';
import { categoryService, productService } from '../../services/campusCartServices';
import { CAMPUS_NAME } from '../../utils/constants';
import CategoryCard from '../../components/CategoryCard/CategoryCard';
import ProductCard from '../../components/ProductCard/ProductCard';
import { LoadingSpinner } from '../../components/common/UIPrimitives';

export default function LandingPage() {
  const [categories, setCategories] = useState([]);
  const [recentProducts, setRecentProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([categoryService.getAll(), productService.getRecent()])
      .then(([cats, recents]) => {
        setCategories(cats);
        setRecentProducts(recents.slice(0, 4));
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-16 pb-8">
      {/* Hero */}
      <section className="relative overflow-hidden border-b border-slate-200 bg-white">
        <div className="mx-auto max-w-7xl px-4 py-16 sm:px-6 sm:py-24 lg:px-8">
          <div className="mx-auto max-w-3xl text-center">
            <span className="inline-flex items-center gap-1.5 rounded-full border border-teal-200 bg-teal-50 px-3.5 py-1 text-xs font-semibold text-teal-800">
              <Sparkles className="h-3.5 w-3.5" />
              Exclusively for {CAMPUS_NAME}
            </span>
            <h1 className="mt-5 text-4xl font-extrabold tracking-tight text-slate-900 sm:text-5xl">
              Everything Your Campus Needs, All in One Place.
            </h1>
            <p className="mt-5 text-lg text-slate-600">
              Buy and sell books, electronics, stationery and everyday essentials directly
              with fellow students.
            </p>
            <div className="mt-8 flex flex-wrap items-center justify-center gap-4">
              <Link to="/browse" className="btn-primary px-6 py-3 text-base">
                Explore Products
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link to="/sell" className="btn-secondary px-6 py-3 text-base">
                Start Selling
              </Link>
            </div>
            <div className="mt-8 flex flex-wrap items-center justify-center gap-6 text-xs font-medium text-slate-500">
              <span className="flex items-center gap-1.5">
                <CheckCircle2 className="h-4 w-4 text-teal-600" />
                Zero Commission
              </span>
              <span className="flex items-center gap-1.5">
                <CheckCircle2 className="h-4 w-4 text-teal-600" />
                On-Campus Meetups
              </span>
              <span className="flex items-center gap-1.5">
                <CheckCircle2 className="h-4 w-4 text-teal-600" />
                Direct Cash or UPI
              </span>
            </div>
          </div>
        </div>
      </section>

      {/* Featured Categories */}
      <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between">
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Featured Categories</h2>
            <p className="mt-1 text-sm text-slate-600">
              Find semester essentials listed by seniors and batchmates
            </p>
          </div>
          <Link to="/browse" className="text-sm font-semibold text-teal-700 hover:text-teal-800">
            Browse all →
          </Link>
        </div>

        {loading ? (
          <LoadingSpinner label="Loading categories..." />
        ) : (
          <div className="mt-6 grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-5">
            {categories.map((cat) => (
              <CategoryCard key={cat.id} category={cat} />
            ))}
          </div>
        )}
      </section>

      {/* Recently Listed Products */}
      <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between">
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Recently Listed Products</h2>
            <p className="mt-1 text-sm text-slate-600">Fresh listings from students on campus</p>
          </div>
          <Link to="/browse" className="text-sm font-semibold text-teal-700 hover:text-teal-800">
            View all listings →
          </Link>
        </div>

        {recentProducts.length > 0 ? (
          <div className="mt-6 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {recentProducts.map((product) => (
              <ProductCard key={product.id} product={product} showWishlist={false} />
            ))}
          </div>
        ) : (
          !loading && (
            <div className="card mt-6 p-8 text-center text-sm text-slate-500">
              No listings available yet. Be the first student to list an item!
            </div>
          )
        )}
      </section>

      {/* How Campus Cart Works */}
      <section id="how-it-works" className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="rounded-3xl border border-slate-200 bg-white p-8 sm:p-12">
          <div className="max-w-2xl">
            <h2 className="text-2xl font-bold text-slate-900">How Campus Cart Works</h2>
            <p className="mt-2 text-sm text-slate-600">
              Simple, safe peer-to-peer trading built specifically for college life.
            </p>
          </div>

          <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {[
              {
                icon: Tag,
                title: '1. List or Browse',
                desc: 'Post unused textbooks, calculators, or cycles in seconds, or filter listings by category and budget.',
              },
              {
                icon: MessageSquare,
                title: '2. Chat & Request',
                desc: 'Message the seller directly and submit a purchase request to reserve the item.',
              },
              {
                icon: Handshake,
                title: '3. Meet on Campus',
                desc: 'Coordinate a convenient public meetup spot like the Library or Student Activity Center.',
              },
              {
                icon: ShieldCheck,
                title: '4. Inspect & Confirm',
                desc: 'Pay directly via Cash or UPI after inspecting the item, then both parties confirm completion.',
              },
            ].map((step) => (
              <div key={step.title} className="rounded-2xl bg-stone-50 p-5 border border-slate-100">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-700 text-white">
                  <step.icon className="h-5 w-5" />
                </div>
                <h3 className="mt-4 text-sm font-bold text-slate-900">{step.title}</h3>
                <p className="mt-1.5 text-xs leading-relaxed text-slate-600">{step.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Why Students Use Campus Cart */}
      <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="grid gap-6 md:grid-cols-3">
          {[
            {
              icon: Search,
              title: 'Student-Friendly Prices',
              desc: 'Save up to 60–75% on semester textbooks, drawing kits, and lab coats compared to buying new.',
            },
            {
              icon: ShieldCheck,
              title: 'Verified Campus Community',
              desc: 'Every member registers with their student ID and department—no anonymous outside strangers.',
            },
            {
              icon: Handshake,
              title: 'Zero Shipping Hassle',
              desc: 'Hand over items between lectures or at hostel gates. No couriers, no delays, no platform fees.',
            },
          ].map((item) => (
            <div key={item.title} className="card p-6">
              <item.icon className="h-6 w-6 text-teal-700" />
              <h3 className="mt-3 text-base font-bold text-slate-900">{item.title}</h3>
              <p className="mt-1.5 text-sm text-slate-600">{item.desc}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
