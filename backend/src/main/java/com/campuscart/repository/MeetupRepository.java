package com.campuscart.repository;

import com.campuscart.entity.Meetup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MeetupRepository extends JpaRepository<Meetup, Long> {

    @Query("SELECT m.purchaseRequest.id FROM Meetup m WHERE m.id = :id")
    Optional<Long> findPurchaseRequestIdById(@Param("id") Long id);

    Optional<Meetup> findByPurchaseRequestId(Long purchaseRequestId);

    @Query("""
            SELECT m FROM Meetup m
            JOIN FETCH m.purchaseRequest pr
            JOIN FETCH pr.product p
            JOIN FETCH pr.buyer b
            JOIN FETCH pr.seller s
            WHERE b.id = :studentId OR s.id = :studentId
            ORDER BY m.meetupDate ASC, m.meetupTime ASC
            """)
    List<Meetup> findByParticipantId(@Param("studentId") Long studentId);
}
