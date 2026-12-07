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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseRequestServiceImpl implements PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProductRepository productRepository;
    private final StudentRepository studentRepository;
    private final TransactionRepository transactionRepository;
    private final MeetupRepository meetupRepository;
    private final PurchaseRequestStateMachine stateMachine;
    private final EntityMapper entityMapper;

    public PurchaseRequestServiceImpl(
            PurchaseRequestRepository purchaseRequestRepository,
            ProductRepository productRepository,
            StudentRepository studentRepository,
            TransactionRepository transactionRepository,
            MeetupRepository meetupRepository,
            PurchaseRequestStateMachine stateMachine,
            EntityMapper entityMapper) {
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.productRepository = productRepository;
        this.studentRepository = studentRepository;
        this.transactionRepository = transactionRepository;
        this.meetupRepository = meetupRepository;
        this.stateMachine = stateMachine;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public PurchaseRequestDto createPurchaseRequest(Long buyerId, CreatePurchaseRequest request) {
        Student buyer = studentRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer account not found."));

        // Pessimistic lock ensures consistent product availability check
        Product product = productRepository.findByIdWithLock(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (product.getSeller().getId().equals(buyerId)) {
            throw new BadRequestException("You cannot submit a purchase request for your own listing.");
        }

        if (product.getStatus() != ProductStatus.AVAILABLE) {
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
        return entityMapper.toPurchaseRequestDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseRequestDto> getMySentRequests(Long buyerId) {
        List<PurchaseRequest> requests = purchaseRequestRepository.findByBuyerIdWithDetails(buyerId);
        List<PurchaseRequestDto> result = new ArrayList<>();
        for (PurchaseRequest pr : requests) {
            result.add(entityMapper.toPurchaseRequestDto(pr));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseRequestDto> getIncomingSellerRequests(Long sellerId) {
        List<PurchaseRequest> requests = purchaseRequestRepository.findBySellerIdWithDetails(sellerId);
        List<PurchaseRequestDto> result = new ArrayList<>();
        for (PurchaseRequest pr : requests) {
            result.add(entityMapper.toPurchaseRequestDto(pr));
        }
        return result;
    }

    @Override
    @Transactional
    public PurchaseRequestDto acceptPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note) {
        PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        if (!pr.getSeller().getId().equals(sellerId)) {
            throw new ForbiddenException("Only the seller of this product can accept purchase requests.");
        }
        if (pr.getBuyer().getId().equals(sellerId)) {
            throw new ForbiddenException("Buyers cannot accept their own purchase requests.");
        }

        // Lock product row to prevent concurrent acceptance / race conditions
        Product product = productRepository.findByIdWithLock(pr.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        stateMachine.validateTransition(pr.getStatus(), PurchaseRequestStatus.ACCEPTED);

        if (product.getStatus() != ProductStatus.AVAILABLE) {
            throw new ConflictException("Product is already reserved or sold and cannot accept another request.");
        }
        if (purchaseRequestRepository.existsByProductIdAndStatus(product.getId(), PurchaseRequestStatus.ACCEPTED)) {
            throw new ConflictException("Another purchase request has already been accepted for this product.");
        }

        pr.setStatus(PurchaseRequestStatus.ACCEPTED);
        if (note != null && note.getNote() != null) {
            pr.setSellerResponseNote(note.getNote().trim());
        }
        product.setStatus(ProductStatus.RESERVED);

        // Reject other pending requests for the same product
        List<PurchaseRequest> competingRequests = purchaseRequestRepository.findByProductIdAndStatusAndIdNot(
                product.getId(), PurchaseRequestStatus.REQUESTED, pr.getId());
        for (PurchaseRequest competing : competingRequests) {
            stateMachine.validateTransition(competing.getStatus(), PurchaseRequestStatus.REJECTED);
            competing.setStatus(PurchaseRequestStatus.REJECTED);
            competing.setSellerResponseNote("Product was reserved for another buyer.");
        }
        purchaseRequestRepository.saveAll(competingRequests);

        // Create pending transaction record
        Transaction transaction = new Transaction();
        transaction.setPurchaseRequest(pr);
        transaction.setProduct(product);
        transaction.setBuyer(pr.getBuyer());
        transaction.setSeller(pr.getSeller());
        transaction.setAgreedPrice(product.getPrice());
        transaction.setStatus(TransactionStatus.PENDING_CONFIRMATION);
        transactionRepository.save(transaction);
        pr.setTransaction(transaction);

        productRepository.save(product);
        PurchaseRequest saved = purchaseRequestRepository.save(pr);
        return entityMapper.toPurchaseRequestDto(saved);
    }

    @Override
    @Transactional
    public PurchaseRequestDto rejectPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note) {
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
        return entityMapper.toPurchaseRequestDto(saved);
    }

    @Override
    @Transactional
    public PurchaseRequestDto cancelPurchaseRequest(Long studentId, Long requestId, PurchaseRequestActionNote note) {
        PurchaseRequest pr = purchaseRequestRepository.findByIdWithLock(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

        boolean isBuyer = pr.getBuyer().getId().equals(studentId);
        boolean isSeller = pr.getSeller().getId().equals(studentId);

        if (!isBuyer && !isSeller) {
            throw new ForbiddenException("You are not authorized to cancel this purchase request.");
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

        // Release product reservation if cancelling an ACCEPTED request
        if (previousStatus == PurchaseRequestStatus.ACCEPTED) {
            Product product = productRepository.findByIdWithLock(pr.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            if (product.getStatus() == ProductStatus.RESERVED) {
                product.setStatus(ProductStatus.AVAILABLE);
                productRepository.save(product);
            }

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
        }

        PurchaseRequest saved = purchaseRequestRepository.save(pr);
        return entityMapper.toPurchaseRequestDto(saved);
    }
}
