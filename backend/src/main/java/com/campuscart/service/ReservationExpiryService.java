package com.campuscart.service;

import com.campuscart.config.AppProperties;
import com.campuscart.entity.*;
import com.campuscart.repository.MeetupRepository;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.PurchaseRequestRepository;
import com.campuscart.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Persistent backend reservation expiry engine.
 * Safe under concurrent access: always locks Product before PurchaseRequest and runs
 * each expiry inside REQUIRES_NEW so caller rollbacks cannot undo committed expiries.
 */
@Service
public class ReservationExpiryService {

    private static final Logger log = LoggerFactory.getLogger(ReservationExpiryService.class);

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;
    private final MeetupRepository meetupRepository;
    private final PurchaseRequestStateMachine stateMachine;
    private final ReservationQueueService queueService;
    private final ReservationNotificationService notificationService;
    private final AppProperties appProperties;
    private final ReservationExpiryService self;

    public ReservationExpiryService(
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            TransactionRepository transactionRepository,
            MeetupRepository meetupRepository,
            PurchaseRequestStateMachine stateMachine,
            ReservationQueueService queueService,
            ReservationNotificationService notificationService,
            AppProperties appProperties,
            @Lazy ReservationExpiryService self) {
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.meetupRepository = meetupRepository;
        this.stateMachine = stateMachine;
        this.queueService = queueService;
        this.notificationService = notificationService;
        this.appProperties = appProperties;
        this.self = self;
    }

    public int processExpiredReservations() {
        return processExpiredReservations(Instant.now());
    }

    public int processExpiredReservations(Instant now) {
        List<Long> overdueIds = purchaseRequestRepository.findIdsByStatusAndExpiresAtLessThanEqual(
                PurchaseRequestStatus.ACCEPTED, now);
        int expiredCount = 0;
        for (Long prId : overdueIds) {
            try {
                if (self.expireSingleIfOverdue(prId, now)) {
                    expiredCount++;
                }
            } catch (Exception ex) {
                log.warn("Failed to expire overdue reservation {}: {}", prId, ex.getMessage());
            }
        }
        return expiredCount;
    }

    public int sendExpiryWarnings() {
        return sendExpiryWarnings(Instant.now());
    }

    public int sendExpiryWarnings(Instant now) {
        long warningHours = Math.max(1L, appProperties.getReservation().getWarningHours());
        Instant warningCutoff = now.plus(Duration.ofHours(warningHours));
        List<Long> warningIds = purchaseRequestRepository.findIdsNeedingExpiryWarning(
                PurchaseRequestStatus.ACCEPTED, now, warningCutoff);
        int sentCount = 0;
        for (Long prId : warningIds) {
            try {
                if (self.sendSingleWarningIfEligible(prId, now, warningCutoff, warningHours)) {
                    sentCount++;
                }
            } catch (Exception ex) {
                log.warn("Failed to send expiry warning for reservation {}: {}", prId, ex.getMessage());
            }
        }
        return sentCount;
    }

    public void expireOverdueForProduct(Long productId) {
        Instant now = Instant.now();
        List<Long> overdueIds = purchaseRequestRepository
                .findIdsByProductIdAndStatusAndExpiresAtLessThanEqual(
                        productId, PurchaseRequestStatus.ACCEPTED, now);
        for (Long prId : overdueIds) {
            self.expireSingleIfOverdue(prId, now);
        }
    }

    public boolean expireIfOverdue(Long purchaseRequestId) {
        return self.expireSingleIfOverdue(purchaseRequestId, Instant.now());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean expireSingleIfOverdue(Long purchaseRequestId, Instant now) {
        Optional<Long> productIdOpt = purchaseRequestRepository.findProductIdById(purchaseRequestId);
        if (productIdOpt.isEmpty()) {
            return false;
        }

        // Consistent lock order: Product first, then PurchaseRequest
        Product product = productRepository.findByIdWithLock(productIdOpt.get()).orElse(null);
        if (product == null) {
            return false;
        }

        PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(purchaseRequestId).orElse(null);
        if (pr == null || !queueService.isOverdue(pr, now)) {
            return false;
        }

        stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.EXPIRED);
        pr.setStatus(PurchaseRequestStatus.EXPIRED);
        pr.setSellerResponseNote("Reservation expired after 48 hours without completed handover.");
        purchaseRequestRepository.save(pr);

        transactionRepository.findByPurchaseRequestId(pr.getId()).ifPresent(tx -> {
            if (tx.getStatus() == TransactionStatus.PENDING_CONFIRMATION) {
                tx.setStatus(TransactionStatus.EXPIRED);
                transactionRepository.save(tx);
            }
        });

        meetupRepository.findByPurchaseRequestId(pr.getId()).ifPresent(meetup -> {
            if (meetup.getStatus() != MeetupStatus.CANCELLED) {
                meetup.setStatus(MeetupStatus.CANCELLED);
                meetupRepository.save(meetup);
            }
        });

        PurchaseRequest promoted = queueService.promoteNextBuyerOrRelease(product, now);
        notificationService.notifyReservationExpired(pr, promoted);

        log.info("Expired reservation {} for product {}. Promoted next request: {}",
                pr.getId(), product.getId(), promoted != null ? promoted.getId() : "none");
        return true;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean sendSingleWarningIfEligible(
            Long purchaseRequestId, Instant now, Instant warningCutoff, long warningHours) {
        PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(purchaseRequestId).orElse(null);
        if (pr == null
                || pr.getStatus() != PurchaseRequestStatus.ACCEPTED
                || pr.getExpiresAt() == null
                || pr.getExpiryWarningSentAt() != null
                || !pr.getExpiresAt().isAfter(now)
                || pr.getExpiresAt().isAfter(warningCutoff)) {
            return false;
        }

        pr.setExpiryWarningSentAt(now);
        purchaseRequestRepository.save(pr);
        notificationService.notifyExpiryWarning(pr, warningHours);
        return true;
    }
}
