package com.campuscart.repository;

import com.campuscart.entity.Transaction;
import com.campuscart.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByPurchaseRequestId(Long purchaseRequestId);

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.product p
            JOIN FETCH t.buyer b
            JOIN FETCH t.seller s
            JOIN FETCH t.purchaseRequest pr
            WHERE b.id = :studentId OR s.id = :studentId
            ORDER BY t.createdAt DESC
            """)
    List<Transaction> findByParticipantId(@Param("studentId") Long studentId);

    long countByStatus(TransactionStatus status);
}
