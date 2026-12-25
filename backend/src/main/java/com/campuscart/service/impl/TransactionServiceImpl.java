package com.campuscart.service.impl;

import com.campuscart.dto.TransactionDto;
import com.campuscart.entity.*;
import com.campuscart.exception.ConflictException;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.PurchaseRequestRepository;
import com.campuscart.repository.TransactionRepository;
import com.campuscart.service.PurchaseRequestStateMachine;
import com.campuscart.service.ReservationExpiryService;
import com.campuscart.service.ReservationNotificationService;
import com.campuscart.service.ReservationQueueService;
import com.campuscart.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProductRepository productRepository;
    private final PurchaseRequestStateMachine stateMachine;
    private final EntityMapper entityMapper;
    private final ReservationExpiryService expiryService;
    private final ReservationQueueService queueService;
    private final ReservationNotificationService notificationService;
    private final TransactionTemplate transactionTemplate;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            PurchaseRequestStateMachine stateMachine,
            EntityMapper entityMapper,
            ReservationExpiryService expiryService,
            ReservationQueueService queueService,
            ReservationNotificationService notificationService,
            TransactionTemplate transactionTemplate) {
        this.transactionRepository = transactionRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.stateMachine = stateMachine;
        this.entityMapper = entityMapper;
        this.expiryService = expiryService;
        this.queueService = queueService;
        this.notificationService = notificationService;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getMyTransactions(Long studentId) {
        List<Transaction> transactions = transactionRepository.findByParticipantId(studentId);
        List<TransactionDto> result = new ArrayList<>();
        for (Transaction tx : transactions) {
            result.add(entityMapper.toTransactionDto(tx));
        }
        return result;
    }

    @Override
    public TransactionDto confirmTransaction(Long studentId, Long transactionId) {
        Long prId = transactionRepository.findPurchaseRequestIdById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));

        // Commit expiry + promotion first so a late confirmation can never succeed or block the queue
        expiryService.expireIfOverdue(prId);

        Long productId = purchaseRequestRepository.findProductIdById(prId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        return transactionTemplate.execute(status -> {
            // Consistent lock order: Product -> PurchaseRequest -> Transaction
            Product product = productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(prId)
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));
            Transaction tx = transactionRepository.findByIdWithLock(transactionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));

            boolean isBuyer = tx.getBuyer().getId().equals(studentId);
            boolean isSeller = tx.getSeller().getId().equals(studentId);
            if (!isBuyer && !isSeller) {
                throw new ForbiddenException("Only the buyer or seller can confirm this transaction.");
            }

            if (tx.getStatus() == TransactionStatus.COMPLETED) {
                return entityMapper.toTransactionDto(tx);
            }
            if (tx.getStatus() == TransactionStatus.CANCELLED) {
                throw new ConflictException("Cancelled transactions cannot be confirmed.");
            }
            if (tx.getStatus() == TransactionStatus.EXPIRED || pr.getStatus() == PurchaseRequestStatus.EXPIRED) {
                throw new ConflictException("This reservation has expired and can no longer be completed.");
            }
            if (queueService.isOverdue(pr, Instant.now())) {
                throw new ConflictException("This reservation has expired and can no longer be completed.");
            }
            if (pr.getStatus() != PurchaseRequestStatus.ACCEPTED) {
                throw new ConflictException("Only active accepted reservations can be confirmed.");
            }

            if (isBuyer) {
                tx.setBuyerConfirmed(true);
            }
            if (isSeller) {
                tx.setSellerConfirmed(true);
            }

            // Complete transaction and mark product SOLD only after both buyer and seller confirm
            if (tx.isBuyerConfirmed() && tx.isSellerConfirmed()) {
                stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.COMPLETED);
                pr.setStatus(PurchaseRequestStatus.COMPLETED);
                product.setStatus(ProductStatus.SOLD);

                tx.setStatus(TransactionStatus.COMPLETED);
                tx.setCompletedAt(LocalDateTime.now());

                purchaseRequestRepository.save(pr);
                productRepository.save(product);

                int closedQueueCount = queueService.closeWaitingRequests(
                        product.getId(), "Product handover was completed with another buyer.");
                notificationService.notifyTransactionCompleted(pr, closedQueueCount);
            }

            Transaction saved = transactionRepository.save(tx);
            return entityMapper.toTransactionDto(saved);
        });
    }
}
