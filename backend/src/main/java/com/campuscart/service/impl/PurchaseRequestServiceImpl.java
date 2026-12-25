package com.campuscart.service.impl;

import com.campuscart.dto.CreatePurchaseRequest;
import com.campuscart.dto.PurchaseRequestActionNote;
import com.campuscart.dto.PurchaseRequestDto;
import com.campuscart.entity.*;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ConflictException;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.*;
import com.campuscart.service.PurchaseRequestService;
import com.campuscart.service.PurchaseRequestStateMachine;
import com.campuscart.service.ReservationExpiryService;
import com.campuscart.service.ReservationNotificationService;
import com.campuscart.service.ReservationQueueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.*;

@Service
public class PurchaseRequestServiceImpl implements PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProductRepository productRepository;
    private final StudentRepository studentRepository;
    private final TransactionRepository transactionRepository;
    private final MeetupRepository meetupRepository;
    private final PurchaseRequestStateMachine stateMachine;
    private final EntityMapper entityMapper;
    private final ReservationQueueService queueService;
    private final ReservationExpiryService expiryService;
    private final ReservationNotificationService notificationService;
    private final TransactionTemplate transactionTemplate;

    public PurchaseRequestServiceImpl(
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            StudentRepository studentRepository,
            TransactionRepository transactionRepository,
            MeetupRepository meetupRepository,
            PurchaseRequestStateMachine stateMachine,
            EntityMapper entityMapper,
            ReservationQueueService queueService,
            ReservationExpiryService expiryService,
            ReservationNotificationService notificationService,
            TransactionTemplate transactionTemplate) {
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.studentRepository = studentRepository;
        this.transactionRepository = transactionRepository;
        this.meetupRepository = meetupRepository;
        this.stateMachine = stateMachine;
        this.entityMapper = entityMapper;
        this.queueService = queueService;
        this.expiryService = expiryService;
        this.notificationService = notificationService;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public PurchaseRequestDto createPurchaseRequest(Long buyerId, CreatePurchaseRequest request) {
        // Lazily expire any overdue reservation on this product before taking the lock
        expiryService.expireOverdueForProduct(request.getProductId());

        return transactionTemplate.execute(status -> {
            Student buyer = studentRepository.findById(buyerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Buyer account not found."));

            // Pessimistic lock ensures consistent product availability & duplicate prevention
            Product product = productRepository.findByIdWithLock(request.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            if (product.getSeller().getId().equals(buyerId)) {
                throw new BadRequestException("You cannot submit a purchase request for your own listing.");
            }

            if (product.getStatus() != ProductStatus.AVAILABLE
                    && product.getStatus() != ProductStatus.RESERVED) {
                throw new ConflictException("This product is currently " + product.getStatus().name().toLowerCase() + " and unavailable.");
            }

            boolean alreadyActive = purchaseRequestRepository.existsByProductIdAndBuyerIdAndStatusIn(
                    product.getId(),
                    buyerId,
                    List.of(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.ACCEPTED)
            );
            if (alreadyActive) {
                throw new ConflictException("You already have an active purchase request for this product.");
            }

            PurchaseRequest pr = new PurchaseRequest();
            pr.setProduct(product);
            pr.setBuyer(buyer);
            pr.setSeller(product.getSeller());
            pr.setStatus(PurchaseRequestStatus.REQUESTED);
            pr.setBuyerNote(request.getBuyerNote() != null ? request.getBuyerNote().trim() : null);

            PurchaseRequest saved = purchaseRequestRepository.save(pr);
            return mapWithQueueInfo(List.of(saved)).get(0);
        });
    }

    @Override
    public List<PurchaseRequestDto> getMySentRequests(Long buyerId) {
        expiryService.processExpiredReservations();
        return transactionTemplate.execute(status -> {
            List<PurchaseRequest> requests = purchaseRequestRepository.findByBuyerIdWithDetails(buyerId);
            return mapWithQueueInfo(requests);
        });
    }

    @Override
    public List<PurchaseRequestDto> getIncomingSellerRequests(Long sellerId) {
        expiryService.processExpiredReservations();
        return transactionTemplate.execute(status -> {
            List<PurchaseRequest> requests = purchaseRequestRepository.findBySellerIdWithDetails(sellerId);
            // Present active reservation first, then pending FCFS queue, then terminal history
            requests.sort((a, b) -> {
                int rankA = sellerSortRank(a.getStatus());
                int rankB = sellerSortRank(b.getStatus());
                if (rankA != rankB) {
                    return Integer.compare(rankA, rankB);
                }
                if (a.getStatus() == PurchaseRequestStatus.REQUESTED) {
                    int createdCmp = a.getCreatedAt().compareTo(b.getCreatedAt());
                    return createdCmp != 0 ? createdCmp : Long.compare(a.getId(), b.getId());
                }
                int updatedCmp = b.getUpdatedAt().compareTo(a.getUpdatedAt());
                return updatedCmp != 0 ? updatedCmp : Long.compare(b.getId(), a.getId());
            });
            return mapWithQueueInfo(requests);
        });
    }

    @Override
    public PurchaseRequestDto acceptPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note) {
        Long productId = purchaseRequestRepository.findProductIdById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        // Release any overdue reservation on this product in its own committed transaction first
        expiryService.expireOverdueForProduct(productId);

        return transactionTemplate.execute(status -> {
            // Consistent lock order: Product first, then PurchaseRequest
            Product product = productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(requestId)
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

            if (!pr.getSeller().getId().equals(sellerId)) {
                throw new ForbiddenException("Only the seller of this product can accept purchase requests.");
            }
            if (pr.getBuyer().getId().equals(sellerId)) {
                throw new ForbiddenException("Buyers cannot accept their own purchase requests.");
            }

            stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.ACCEPTED);

            if (product.getStatus() != ProductStatus.AVAILABLE) {
                throw new ConflictException("Product is already reserved or sold and cannot accept another request.");
            }
            if (purchaseRequestRepository.existsByProductIdAndStatus(product.getId(), PurchaseRequestStatus.ACCEPTED)) {
                throw new ConflictException("Another purchase request has already been accepted for this product.");
            }

            // Enforce strict First-Come-First-Served order among pending REQUESTED entries
            Optional<PurchaseRequest> earliestPending = purchaseRequestRepository
                    .findFirstByProductIdAndStatusOrderByCreatedAtAscIdAsc(
                            product.getId(), PurchaseRequestStatus.REQUESTED);
            if (earliestPending.isPresent() && !earliestPending.get().getId().equals(pr.getId())) {
                throw new ConflictException(
                        "Please process the earliest pending request in the queue first (first-come-first-served).");
            }

            if (note != null && note.getNote() != null) {
                pr.setSellerResponseNote(note.getNote().trim());
            }

            // Activate 48-hour reservation; competing REQUESTED entries stay waiting in the queue
            PurchaseRequest saved = queueService.activateReservation(pr, product, Instant.now(), false);
            return mapWithQueueInfo(List.of(saved)).get(0);
        });
    }

    @Override
    public PurchaseRequestDto rejectPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note) {
        Long productId = purchaseRequestRepository.findProductIdById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        return transactionTemplate.execute(status -> {
            productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(requestId)
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

            if (!pr.getSeller().getId().equals(sellerId)) {
                throw new ForbiddenException("Only the seller can reject this purchase request.");
            }

            stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.REJECTED);

            pr.setStatus(PurchaseRequestStatus.REJECTED);
            if (note != null && note.getNote() != null) {
                pr.setSellerResponseNote(note.getNote().trim());
            }

            PurchaseRequest saved = purchaseRequestRepository.save(pr);
            return mapWithQueueInfo(List.of(saved)).get(0);
        });
    }

    @Override
    public PurchaseRequestDto cancelPurchaseRequest(Long studentId, Long requestId, PurchaseRequestActionNote note) {
        Long productId = purchaseRequestRepository.findProductIdById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        // If the reservation already expired, commit expiry + promotion before evaluating cancellation
        expiryService.expireIfOverdue(requestId);

        return transactionTemplate.execute(status -> {
            // Consistent lock order: Product first, then PurchaseRequest
            Product product = productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(requestId)
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

            boolean isBuyer = pr.getBuyer().getId().equals(studentId);
            boolean isSeller = pr.getSeller().getId().equals(studentId);

            if (!isBuyer && !isSeller) {
                throw new ForbiddenException("You are not authorized to cancel this purchase request.");
            }
            if (pr.getStatus() == PurchaseRequestStatus.EXPIRED) {
                throw new ConflictException("This reservation has already expired and been released.");
            }
            if (pr.getStatus() == PurchaseRequestStatus.COMPLETED) {
                throw new ConflictException("Completed transactions cannot be cancelled.");
            }
            if (pr.getStatus() == PurchaseRequestStatus.REQUESTED && !isBuyer) {
                throw new ForbiddenException("Only the buyer can cancel a pending request.");
            }

            PurchaseRequestStatus previousStatus = pr.getStatus();
            stateMachine.validateTransition(previousStatus, PurchaseRequestStatus.CANCELLED);

            pr.setStatus(PurchaseRequestStatus.CANCELLED);
            if (note != null && note.getNote() != null) {
                if (isSeller) {
                    pr.setSellerResponseNote(note.getNote().trim());
                } else {
                    pr.setBuyerNote(note.getNote().trim());
                }
            }
            PurchaseRequest saved = purchaseRequestRepository.save(pr);

            PurchaseRequest promotedNext = null;
            if (previousStatus == PurchaseRequestStatus.ACCEPTED) {
                transactionRepository.findByPurchaseRequestId(pr.getId()).ifPresent(tx -> {
                    if (tx.getStatus() == TransactionStatus.PENDING_CONFIRMATION) {
                        tx.setStatus(TransactionStatus.CANCELLED);
                        transactionRepository.save(tx);
                    }
                });

                meetupRepository.findByPurchaseRequestId(pr.getId()).ifPresent(meetup -> {
                    meetup.setStatus(MeetupStatus.CANCELLED);
                    meetupRepository.save(meetup);
                });

                // Automatically promote next waiting buyer in FCFS order, or return product to AVAILABLE
                promotedNext = queueService.promoteNextBuyerOrRelease(product, Instant.now());
            }

            notificationService.notifyRequestCancelled(
                    saved,
                    isSeller,
                    previousStatus == PurchaseRequestStatus.ACCEPTED,
                    promotedNext);

            return mapWithQueueInfo(List.of(saved)).get(0);
        });
    }

    private int sellerSortRank(PurchaseRequestStatus status) {
        return switch (status) {
            case ACCEPTED -> 0;
            case REQUESTED -> 1;
            default -> 2;
        };
    }

    private List<PurchaseRequestDto> mapWithQueueInfo(List<PurchaseRequest> requests) {
        if (requests.isEmpty()) {
            return List.of();
        }

        Set<Long> productIds = new HashSet<>();
        for (PurchaseRequest pr : requests) {
            if (pr.getStatus() == PurchaseRequestStatus.REQUESTED
                    || pr.getStatus() == PurchaseRequestStatus.ACCEPTED) {
                productIds.add(pr.getProduct().getId());
            }
        }

        Map<Long, List<Long>> queueByProduct = new HashMap<>();
        if (!productIds.isEmpty()) {
            List<PurchaseRequest> waitingEntries = purchaseRequestRepository
                    .findQueueByProductIdsAndStatus(productIds, PurchaseRequestStatus.REQUESTED);
            for (PurchaseRequest entry : waitingEntries) {
                queueByProduct
                        .computeIfAbsent(entry.getProduct().getId(), k -> new ArrayList<>())
                        .add(entry.getId());
            }
        }

        List<PurchaseRequestDto> result = new ArrayList<>(requests.size());
        for (PurchaseRequest pr : requests) {
            List<Long> queue = queueByProduct.get(pr.getProduct().getId());
            Integer queueLength = null;
            Integer queuePosition = null;
            if (pr.getStatus() == PurchaseRequestStatus.REQUESTED && queue != null) {
                queueLength = queue.size();
                int idx = queue.indexOf(pr.getId());
                if (idx >= 0) {
                    queuePosition = idx + 1;
                }
            } else if (pr.getStatus() == PurchaseRequestStatus.ACCEPTED) {
                queueLength = queue != null ? queue.size() : 0;
            }
            result.add(entityMapper.toPurchaseRequestDto(pr, queuePosition, queueLength));
        }
        return result;
    }
}
