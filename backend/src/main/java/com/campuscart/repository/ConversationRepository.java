package com.campuscart.repository;

import com.campuscart.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("""
            SELECT DISTINCT c FROM Conversation c
            JOIN c.participants p1
            JOIN c.participants p2
            WHERE c.product.id = :productId
              AND p1.student.id = :studentOneId
              AND p2.student.id = :studentTwoId
            """)
    Optional<Conversation> findByProductAndParticipants(
            @Param("productId") Long productId,
            @Param("studentOneId") Long studentOneId,
            @Param("studentTwoId") Long studentTwoId
    );

    @Query("""
            SELECT DISTINCT c FROM Conversation c
            JOIN c.participants cp
            JOIN FETCH c.product p
            WHERE cp.student.id = :studentId
            ORDER BY c.updatedAt DESC
            """)
    List<Conversation> findByParticipantStudentId(@Param("studentId") Long studentId);
}
