import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import ProtectedRoute from '../components/ProtectedRoute/ProtectedRoute';
import * as AuthContextModule from '../context/AuthContext';

describe('ProtectedRoute', () => {
  it('redirects unauthenticated users to login', () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({
      isAuthenticated: false,
      isAdmin: false,
      loading: false,
    });

    render(
      <MemoryRouter initialEntries={['/wishlist']}>
        <Routes>
          <Route path="/login" element={<div>Login Page</div>} />
          <Route
            path="/wishlist"
            element={
              <ProtectedRoute>
                <div>Wishlist Page</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('Login Page')).toBeInTheDocument();
  });

  it('blocks non-admin student from admin route', () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({
      isAuthenticated: true,
      isAdmin: false,
      loading: false,
    });

    render(
      <MemoryRouter initialEntries={['/admin']}>
        <Routes>
          <Route path="/home" element={<div>Student Home</div>} />
          <Route
            path="/admin"
            element={
              <ProtectedRoute requireAdmin>
                <div>Admin Console</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('Student Home')).toBeInTheDocument();
  });
});
