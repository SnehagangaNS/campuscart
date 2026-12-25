import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import ProductDetailsPage from '../pages/ProductDetails/ProductDetailsPage';
import { productService, purchaseRequestService } from '../services/campusCartServices';
import * as AuthContextModule from '../context/AuthContext';
import * as ToastContextModule from '../context/ToastContext';

describe('ProductDetailsPage RESERVED queue joining', () => {
  it('shows RESERVED status and Join Queue button for eligible buyers and submits request', async () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({
      isAuthenticated: true,
      user: { id: 30, fullName: 'Harshini' },
    });
    const showToast = vi.fn();
    vi.spyOn(ToastContextModule, 'useToast').mockReturnValue({ showToast });
    vi.spyOn(productService, 'getById').mockResolvedValue({
      id: 50,
      title: 'BOOK',
      description: 'Engineering textbook',
      price: 500,
      condition: 'GOOD',
      status: 'RESERVED',
      categoryName: 'Books',
      sellerId: 10,
      sellerName: 'Bhavana',
      sellerDepartment: 'CSE',
      sellerSemester: 6,
      images: [],
      inWishlist: false,
      createdAt: new Date().toISOString(),
    });
    const createSpy = vi.spyOn(purchaseRequestService, 'create').mockResolvedValue({
      id: 2,
      status: 'REQUESTED',
      reservationStatus: 'WAITING',
      queuePosition: 1,
    });

    render(
      <MemoryRouter initialEntries={['/products/50']}>
        <Routes>
          <Route path="/products/:id" element={<ProductDetailsPage />} />
          <Route path="/requests" element={<div>Requests Page</div>} />
        </Routes>
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('RESERVED')).toBeInTheDocument();
    });

    expect(
      screen.getByText(/This product is currently reserved for another buyer/i)
    ).toBeInTheDocument();

    const joinBtn = screen.getByRole('button', { name: /Request Product \/ Join Queue/i });
    expect(joinBtn).toBeInTheDocument();

    await userEvent.click(joinBtn);
    await waitFor(() => {
      expect(createSpy).toHaveBeenCalledWith({ productId: 50, buyerNote: undefined });
      expect(showToast).toHaveBeenCalledWith('You have joined the waiting queue!');
    });
  });

  it('hides request button when product is SOLD', async () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({
      isAuthenticated: true,
      user: { id: 30, fullName: 'Harshini' },
    });
    vi.spyOn(ToastContextModule, 'useToast').mockReturnValue({ showToast: vi.fn() });
    vi.spyOn(productService, 'getById').mockResolvedValue({
      id: 51,
      title: 'Sold Book',
      description: 'Already sold',
      price: 500,
      condition: 'GOOD',
      status: 'SOLD',
      categoryName: 'Books',
      sellerId: 10,
      sellerName: 'Bhavana',
      sellerDepartment: 'CSE',
      sellerSemester: 6,
      images: [],
      inWishlist: false,
      createdAt: new Date().toISOString(),
    });

    render(
      <MemoryRouter initialEntries={['/products/51']}>
        <Routes>
          <Route path="/products/:id" element={<ProductDetailsPage />} />
        </Routes>
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('SOLD')).toBeInTheDocument();
    });
    expect(screen.queryByRole('button', { name: /Join Queue|Send Purchase Request/i })).not.toBeInTheDocument();
  });
});
