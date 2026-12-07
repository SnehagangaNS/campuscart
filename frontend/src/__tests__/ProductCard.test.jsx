import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import ProductCard from '../components/ProductCard/ProductCard';

describe('ProductCard', () => {
  it('renders product title, formatted price, condition, and seller', () => {
    const product = {
      id: 1,
      title: 'Engineering Mathematics Textbook',
      price: 150,
      originalPrice: 600,
      condition: 'GOOD',
      status: 'AVAILABLE',
      categoryName: 'Books',
      sellerName: 'Aarav Sharma',
      primaryImageUrl: '/uploads/seed/math-book.svg',
      inWishlist: false,
    };

    render(
      <MemoryRouter>
        <ProductCard product={product} onToggleWishlist={vi.fn()} />
      </MemoryRouter>
    );

    expect(screen.getByText('Engineering Mathematics Textbook')).toBeInTheDocument();
    expect(screen.getByText('₹150')).toBeInTheDocument();
    expect(screen.getByText('75% off')).toBeInTheDocument();
    expect(screen.getByText('Good')).toBeInTheDocument();
    expect(screen.getByText('Aarav Sharma')).toBeInTheDocument();
  });
});
