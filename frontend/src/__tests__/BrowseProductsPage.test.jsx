import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import BrowseProductsPage from '../pages/BrowseProducts/BrowseProductsPage';
import { categoryService, productService } from '../services/campusCartServices';
import * as AuthContextModule from '../context/AuthContext';
import * as ToastContextModule from '../context/ToastContext';

describe('BrowseProductsPage', () => {
  it('renders products from backend and handles empty state', async () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({ isAuthenticated: false });
    vi.spyOn(ToastContextModule, 'useToast').mockReturnValue({ showToast: vi.fn() });
    vi.spyOn(categoryService, 'getAll').mockResolvedValue([
      { id: 1, name: 'Books', productCount: 1 },
    ]);
    vi.spyOn(productService, 'search').mockResolvedValue({
      content: [
        {
          id: 10,
          title: 'Data Structures Textbook',
          price: 200,
          condition: 'LIKE_NEW',
          status: 'AVAILABLE',
          categoryName: 'Books',
          sellerName: 'Aarav Sharma',
          inWishlist: false,
        },
      ],
      totalElements: 1,
      totalPages: 1,
      page: 0,
      last: true,
    });

    render(
      <MemoryRouter>
        <BrowseProductsPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Data Structures Textbook')).toBeInTheDocument();
    });
    expect(screen.getByText('1 item available')).toBeInTheDocument();
  });

  it('displays error alert when backend search fails', async () => {
    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({ isAuthenticated: false });
    vi.spyOn(ToastContextModule, 'useToast').mockReturnValue({ showToast: vi.fn() });
    vi.spyOn(categoryService, 'getAll').mockResolvedValue([]);
    vi.spyOn(productService, 'search').mockRejectedValue(new Error('Network Error'));

    render(
      <MemoryRouter>
        <BrowseProductsPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Network Error')).toBeInTheDocument();
    });
  });
});
