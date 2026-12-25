import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import PurchaseRequestsPage from '../pages/PurchaseRequests/PurchaseRequestsPage';
import { purchaseRequestService } from '../services/campusCartServices';
import * as AuthContextModule from '../context/AuthContext';
import * as ToastContextModule from '../context/ToastContext';

describe('PurchaseRequestsPage queue and 48-hour countdown', () => {
  it('displays live HH:MM:SS countdown for ACCEPTED and WAITING + Queue Position for queued buyers', async () => {
    const futureExpiry = new Date(Date.now() + 47 * 3600 * 1000 + 59 * 60 * 1000 + 45 * 1000).toISOString();

    vi.spyOn(AuthContextModule, 'useAuth').mockReturnValue({
      user: { id: 10, fullName: 'Bhavana' },
    });
    vi.spyOn(ToastContextModule, 'useToast').mockReturnValue({ showToast: vi.fn() });
    vi.spyOn(purchaseRequestService, 'getAll').mockImplementation(async (type) => {
      if (type === 'sent') return [];
      return [
        {
          id: 1,
          productId: 50,
          productTitle: 'BOOK',
          productPrice: 500,
          productStatus: 'RESERVED',
          buyerId: 20,
          buyerName: 'Poorvika',
          buyerDepartment: 'CSE',
          sellerId: 10,
          sellerName: 'Bhavana',
          sellerDepartment: 'CSE',
          status: 'ACCEPTED',
          reservationStatus: 'ACTIVE',
          promotedFromQueue: false,
          acceptedAt: new Date().toISOString(),
          expiresAt: futureExpiry,
          createdAt: new Date().toISOString(),
        },
        {
          id: 2,
          productId: 50,
          productTitle: 'BOOK',
          productPrice: 500,
          productStatus: 'RESERVED',
          buyerId: 30,
          buyerName: 'Harshini',
          buyerDepartment: 'ISE',
          sellerId: 10,
          sellerName: 'Bhavana',
          sellerDepartment: 'CSE',
          status: 'REQUESTED',
          reservationStatus: 'WAITING',
          queuePosition: 1,
          queueLength: 1,
          createdAt: new Date().toISOString(),
        },
      ];
    });

    render(
      <MemoryRouter>
        <PurchaseRequestsPage />
      </MemoryRouter>
    );

    // Switch to Incoming Requests tab
    const incomingTab = await screen.findByRole('button', { name: /Incoming Requests \(2\)/i });
    incomingTab.click();

    await waitFor(() => {
      expect(screen.getByText('ACCEPTED')).toBeInTheDocument();
      expect(screen.getByText('WAITING')).toBeInTheDocument();
    });

    expect(screen.getByText('RESERVED')).toBeInTheDocument();
    expect(screen.getByText('Reservation Expires In')).toBeInTheDocument();
    expect(screen.getByText(/^47:59:\d{2}$/)).toBeInTheDocument();
    expect(screen.getByText('Queue Position: 1')).toBeInTheDocument();
    expect(screen.queryByText('REJECTED')).not.toBeInTheDocument();
    // Accept button must not appear while product is already RESERVED
    expect(screen.queryByRole('button', { name: /^Accept$/i })).not.toBeInTheDocument();
  });
});
