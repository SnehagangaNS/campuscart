package com.campuscart.repository;

import com.campuscart.entity.PurchaseRequest;
import com.campuscart.entity.PurchaseRequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pr FROM PurchaseRequest pr WHERE pr.id = :id")
    Optional<PurchaseRequest> findByIdWithLock(@Param("id") Long id);

    @Query("""
            SELECT pr FROM PurchaseRequest pr
            JOIN FETCH pr.product p
            JOIN FETCH p.category c
            JOIN FETCH pr.buyer b
            JOIN FETCH pr.seller s
            LEFT JOIN FETCH pr.meetup m
            LEFT JOIN FETCH pr.transaction t
            WHERE pr.id = :id
            """)
    Optional<PurchaseRequest> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT pr FROM PurchaseRequest pr
            JOIN FETCH pr.product p
            JOIN FETCH p.category c
            JOIN FETCH pr.buyer b
            JOIN FETCH pr.seller s
            LEFT JOIN FETCH pr.meetup m
            LEFT JOIN FETCH pr.transaction t
            WHERE pr.buyer.id = :buyerId
            ORDER BY pr.createdAt DESC
            """)
    List<PurchaseRequest> findByBuyerIdWithDetails(@Param("buyerId") Long buyerId);

    @Query("""
            SELECT pr FROM PurchaseRequest pr
            JOIN FETCH pr.product p
            JOIN FETCH p.category c
            JOIN FETCH pr.buyer b
            JOIN FETCH pr.seller s
            LEFT JOIN FETCH pr.meetup m
            LEFT JOIN FETCH pr.transaction t
            WHERE pr.seller.id = :sellerId
            ORDER BY pr.createdAt DESC
            """)
    List<PurchaseRequest> findBySellerIdWithDetails(@Param("sellerId") Long sellerId);

    boolean existsByProductIdAndBuyerIdAndStatusIn(
            Long productId, Long buyerId, Collection<PurchaseRequestStatus> statuses);

    boolean existsByProductIdAndStatus(Long productId, PurchaseRequestStatus status);

    List<PurchaseRequest> findByProductIdAndStatusAndIdNot(
            Long productId, PurchaseRequestStatus status, Long excludedId);

    long countByStatus(PurchaseRequestStatus status);
}
