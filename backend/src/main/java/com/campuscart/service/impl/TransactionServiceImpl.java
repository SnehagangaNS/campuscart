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
import com.campuscart.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            PurchaseRequestStateMachine stateMachine,
            EntityMapper entityMapper) {
        this.transactionRepository = transactionRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.stateMachine = stateMachine;
        this.entityMapper = entityMapper;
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
    @Transactional
    public TransactionDto confirmTransaction(Long studentId, Long transactionId) {
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));

        boolean isBuyer = tx.getBuyer().getId().equals(studentId);
        boolean isSeller = tx.getSeller().getId().equals(studentId);
        if (!isBuyer && !isSeller) {
            throw new ForbiddenException("Only the buyer or seller can confirm this transaction.");
        }

        if (tx.getStatus() == TransactionStatus.CANCELLED) {
            throw new ConflictException("Cancelled transactions cannot be confirmed.");
        }
        if (tx.getStatus() == TransactionStatus.COMPLETED) {
            return entityMapper.toTransactionDto(tx);
        }

        if (isBuyer) {
            tx.setBuyerConfirmed(true);
        }
        if (isSeller) {
            tx.setSellerConfirmed(true);
        }

        // Complete transaction and mark product SOLD only after both buyer and seller confirm
        if (tx.isBuyerConfirmed() && tx.isSellerConfirmed()) {
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(tx.getPurchaseRequest().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));
            Product product = productRepository.findByIdWithLock(tx.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.COMPLETED);
            pr.setStatus(PurchaseRequestStatus.COMPLETED);
            product.setStatus(ProductStatus.SOLD);

            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setCompletedAt(LocalDateTime.now());

            purchaseRequestRepository.save(pr);
            productRepository.save(product);
        }

        Transaction saved = transactionRepository.save(tx);
        return entityMapper.toTransactionDto(saved);
    }
}
