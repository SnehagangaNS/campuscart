package com.campuscart.service;

import com.campuscart.config.AppProperties;
import com.campuscart.entity.*;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.PurchaseRequestRepository;
import com.campuscart.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Shared queue-promotion and reservation-lifecycle operations.
 * Callers MUST hold a PESSIMISTIC_WRITE lock on the Product row before invoking mutating methods.
 */
@Service
public class ReservationQueueService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;
    private final PurchaseRequestStateMachine stateMachine;
    private final ReservationNotificationService notificationService;
    private final AppProperties appProperties;

    public ReservationQueueService(
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            TransactionRepository transactionRepository,
            PurchaseRequestStateMachine stateMachine,
            ReservationNotificationService notificationService,
            AppProperties appProperties) {
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.stateMachine = stateMachine;
        this.notificationService = notificationService;
        this.appProperties = appProperties;
    }

    public Instant calculateExpiry(Instant acceptedAt) {
        long hours = Math.max(1L, appProperties.getReservation().getDurationHours());
        return acceptedAt.plus(Duration.ofHours(hours));
    }

    public boolean isOverdue(PurchaseRequest pr, Instant now) {
        return pr.getStatus() == PurchaseRequestStatus.ACCEPTED
                && pr.getExpiresAt() != null
                && !now.isBefore(pr.getExpiresAt());
    }

    public PurchaseRequest activateReservation(
            PurchaseRequest pr, Product product, Instant now, boolean promotedFromQueue) {
        stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.ACCEPTED);

        pr.setStatus(PurchaseRequestStatus.ACCEPTED);
        pr.setAcceptedAt(now);
        pr.setExpiresAt(calculateExpiry(now));
        pr.setExpiryWarningSentAt(null);
        pr.setPromotedFromQueue(promotedFromQueue);

        if (promotedFromQueue && (pr.getSellerResponseNote() == null || pr.getSellerResponseNote().isBlank())) {
            pr.setSellerResponseNote("Automatically promoted from the waiting queue.");
        }

        product.setStatus(ProductStatus.RESERVED);
        productRepository.save(product);

        PurchaseRequest saved = purchaseRequestRepository.save(pr);

        Transaction transaction = transactionRepository.findByPurchaseRequestId(saved.getId())
                .orElseGet(() -> {
                    Transaction tx = new Transaction();
                    tx.setPurchaseRequest(saved);
                    tx.setProduct(product);
                    tx.setBuyer(saved.getBuyer());
                    tx.setSeller(saved.getSeller());
                    tx.setAgreedPrice(product.getPrice());
                    tx.setStatus(TransactionStatus.PENDING_CONFIRMATION);
                    return transactionRepository.save(tx);
                });
        saved.setTransaction(transaction);

        if (promotedFromQueue) {
            notificationService.notifyBuyerPromoted(saved);
        } else {
            notificationService.notifyRequestAccepted(saved);
        }
        return saved;
    }

    /**
     * Promotes the earliest eligible REQUESTED buyer in FCFS order (createdAt ASC, id ASC).
     * If no waiting buyer exists, releases the product back to AVAILABLE.
     */
    public PurchaseRequest promoteNextBuyerOrRelease(Product product, Instant now) {
        if (product.getStatus() == ProductStatus.SOLD || product.getStatus() == ProductStatus.REMOVED) {
            return null;
        }

        // Guard: never create a second active reservation
        if (purchaseRequestRepository.existsByProductIdAndStatus(product.getId(), PurchaseRequestStatus.ACCEPTED)) {
            return null;
        }

        Optional<PurchaseRequest> nextOpt = purchaseRequestRepository
                .findFirstByProductIdAndStatusOrderByCreatedAtAscIdAsc(
                        product.getId(), PurchaseRequestStatus.REQUESTED);

        if (nextOpt.isPresent()) {
            PurchaseRequest next = purchaseRequestRepository.findByIdWithLock(nextOpt.get().getId())
                    .orElse(null);
            if (next != null && next.getStatus() == PurchaseRequestStatus.REQUESTED) {
                return activateReservation(next, product, now, true);
            }
        }

        if (product.getStatus() == ProductStatus.RESERVED) {
            product.setStatus(ProductStatus.AVAILABLE);
            productRepository.save(product);
        }
        return null;
    }

    /**
     * Closes all remaining waiting requests when a transaction completes without deleting history.
     */
    public int closeWaitingRequests(Long productId, String reasonNote) {
        List<PurchaseRequest> waiting = purchaseRequestRepository
                .findByProductIdAndStatusOrderByCreatedAtAscIdAsc(productId, PurchaseRequestStatus.REQUESTED);
        for (PurchaseRequest req : waiting) {
            stateMachine.validateTransition(req.getStatus(), PurchaseRequestStatus.CLOSED);
            req.setStatus(PurchaseRequestStatus.CLOSED);
            req.setSellerResponseNote(reasonNote);
        }
        if (!waiting.isEmpty()) {
            purchaseRequestRepository.saveAll(waiting);
        }
        return waiting.size();
    }
}
