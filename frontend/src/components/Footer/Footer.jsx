import { Link } from 'react-router-dom';
import { ShoppingBag } from 'lucide-react';
import { CAMPUS_NAME } from '../../utils/constants';

export default function Footer() {
  return (
    <footer className="mt-16 border-t border-slate-200 bg-white">
      <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <div className="grid gap-8 md:grid-cols-4">
          <div className="md:col-span-2">
            <div className="flex items-center gap-2.5">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-teal-700 text-white">
                <ShoppingBag className="h-5 w-5" />
              </div>
              <span className="text-base font-extrabold tracking-tight text-slate-900">
                CAMPUS <span className="text-teal-700">CART</span>
              </span>
            </div>
            <p className="mt-3 max-w-md text-sm text-slate-600">
              Buy and sell second-hand textbooks, electronics, cycles, and hostel essentials
              directly with fellow students at {CAMPUS_NAME}. Meet on campus and settle via
              cash or UPI with zero platform fees.
            </p>
          </div>

          <div>
            <h4 className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Marketplace
            </h4>
            <ul className="mt-3 space-y-2 text-sm text-slate-600">
              <li><Link to="/browse" className="hover:text-teal-700">Browse Products</Link></li>
              <li><Link to="/sell" className="hover:text-teal-700">Sell an Item</Link></li>
              <li><Link to="/wishlist" className="hover:text-teal-700">Wishlist</Link></li>
              <li><Link to="/requests" className="hover:text-teal-700">Purchase Requests</Link></li>
            </ul>
          </div>

          <div>
            <h4 className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Campus Safety
            </h4>
            <ul className="mt-3 space-y-2 text-sm text-slate-600">
              <li>Meet in public campus spots</li>
              <li>Inspect items before paying</li>
              <li>Direct Cash or UPI between peers</li>
              <li>No shipping or hidden fees</li>
            </ul>
          </div>
        </div>

        <div className="mt-8 flex flex-col items-center justify-between gap-2 border-t border-slate-100 pt-6 text-xs text-slate-500 sm:flex-row">
          <p>© {new Date().getFullYear()} Campus Cart. Built for students, by students.</p>
          <p>Single-Campus Student Marketplace</p>
        </div>
      </div>
    </footer>
  );
}
