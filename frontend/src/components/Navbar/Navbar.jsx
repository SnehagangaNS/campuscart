import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Heart,
  LogOut,
  Menu,
  MessageSquare,
  PackageCheck,
  PlusCircle,
  ShieldCheck,
  ShoppingBag,
  User,
  X,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export default function Navbar() {
  const { isAuthenticated, isAdmin, user, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    setMobileOpen(false);
    navigate('/');
  };

  const navLinkClass = ({ isActive }) =>
    `inline-flex items-center gap-1.5 rounded-lg px-3 py-2 text-sm font-medium transition ${
      isActive
        ? 'bg-teal-50 text-teal-800'
        : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
    }`;

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/95 backdrop-blur-md">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3 sm:px-6 lg:px-8">
        <Link
          to={isAuthenticated ? '/home' : '/'}
          className="flex items-center gap-2.5 text-slate-900"
        >
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-teal-700 text-white shadow-sm">
            <ShoppingBag className="h-5 w-5" />
          </div>
          <div className="leading-tight">
            <span className="text-base font-extrabold tracking-tight text-slate-900">
              CAMPUS <span className="text-teal-700">CART</span>
            </span>
            <p className="hidden text-[10px] font-medium text-slate-500 sm:block">
              Your Campus. Your Marketplace.
            </p>
          </div>
        </Link>

        {/* Desktop Nav */}
        <nav className="hidden items-center gap-1 md:flex">
          <NavLink to={isAuthenticated ? '/home' : '/'} className={navLinkClass}>
            Home
          </NavLink>
          <NavLink to="/browse" className={navLinkClass}>
            Browse Products
          </NavLink>
          <NavLink to="/sell" className={navLinkClass}>
            <PlusCircle className="h-4 w-4" />
            Sell
          </NavLink>
          {!isAuthenticated && (
            <a
              href="/#how-it-works"
              className="rounded-lg px-3 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            >
              How It Works
            </a>
          )}
          {isAuthenticated && (
            <>
              <NavLink to="/wishlist" className={navLinkClass}>
                <Heart className="h-4 w-4" />
                Wishlist
              </NavLink>
              <NavLink to="/chat" className={navLinkClass}>
                <MessageSquare className="h-4 w-4" />
                Chats
              </NavLink>
              <NavLink to="/requests" className={navLinkClass}>
                <PackageCheck className="h-4 w-4" />
                Requests
              </NavLink>
              {isAdmin && (
                <NavLink to="/admin" className={navLinkClass}>
                  <ShieldCheck className="h-4 w-4 text-amber-600" />
                  Admin
                </NavLink>
              )}
            </>
          )}
        </nav>

        {/* Right Actions */}
        <div className="hidden items-center gap-2.5 md:flex">
          {isAuthenticated ? (
            <>
              <Link
                to="/profile"
                className="flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5 text-sm font-medium text-slate-700 transition hover:bg-slate-100"
              >
                <User className="h-4 w-4 text-teal-700" />
                <span className="max-w-[120px] truncate">{user?.fullName?.split(' ')[0]}</span>
              </Link>
              <button
                onClick={handleLogout}
                className="inline-flex items-center gap-1.5 rounded-xl px-3 py-2 text-sm font-medium text-slate-600 transition hover:bg-red-50 hover:text-red-700"
                title="Logout"
              >
                <LogOut className="h-4 w-4" />
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn-secondary py-2">
                Login
              </Link>
              <Link to="/register" className="btn-primary py-2">
                Register
              </Link>
            </>
          )}
        </div>

        {/* Mobile Menu Toggle */}
        <button
          onClick={() => setMobileOpen(!mobileOpen)}
          className="inline-flex items-center justify-center rounded-xl p-2 text-slate-600 hover:bg-slate-100 md:hidden"
          aria-label="Toggle navigation menu"
        >
          {mobileOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
        </button>
      </div>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="border-t border-slate-200 bg-white px-4 py-4 md:hidden">
          <div className="flex flex-col gap-1.5">
            <NavLink
              to={isAuthenticated ? '/home' : '/'}
              onClick={() => setMobileOpen(false)}
              className={navLinkClass}
            >
              Home
            </NavLink>
            <NavLink to="/browse" onClick={() => setMobileOpen(false)} className={navLinkClass}>
              Browse Products
            </NavLink>
            <NavLink to="/sell" onClick={() => setMobileOpen(false)} className={navLinkClass}>
              Sell Products
            </NavLink>
            {isAuthenticated ? (
              <>
                <NavLink to="/wishlist" onClick={() => setMobileOpen(false)} className={navLinkClass}>
                  Wishlist
                </NavLink>
                <NavLink to="/chat" onClick={() => setMobileOpen(false)} className={navLinkClass}>
                  Chats
                </NavLink>
                <NavLink to="/requests" onClick={() => setMobileOpen(false)} className={navLinkClass}>
                  Purchase Requests & Meetups
                </NavLink>
                <NavLink to="/profile" onClick={() => setMobileOpen(false)} className={navLinkClass}>
                  My Profile
                </NavLink>
                {isAdmin && (
                  <NavLink to="/admin" onClick={() => setMobileOpen(false)} className={navLinkClass}>
                    Admin Dashboard
                  </NavLink>
                )}
                <button
                  onClick={handleLogout}
                  className="mt-2 flex items-center gap-2 rounded-xl bg-red-50 px-3 py-2.5 text-sm font-semibold text-red-700"
                >
                  <LogOut className="h-4 w-4" />
                  Logout
                </button>
              </>
            ) : (
              <div className="mt-3 grid grid-cols-2 gap-2">
                <Link
                  to="/login"
                  onClick={() => setMobileOpen(false)}
                  className="btn-secondary text-center"
                >
                  Login
                </Link>
                <Link
                  to="/register"
                  onClick={() => setMobileOpen(false)}
                  className="btn-primary text-center"
                >
                  Register
                </Link>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
