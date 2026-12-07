package com.campuscart.repository;

import com.campuscart.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
            SELECT m FROM Message m
            JOIN FETCH m.sender s
            WHERE m.conversation.id = :conversationId
            ORDER BY m.createdAt ASC, m.id ASC
            """)
    List<Message> findByConversationIdWithSender(@Param("conversationId") Long conversationId);

    Optional<Message> findTopByConversationIdOrderByCreatedAtDescIdDesc(Long conversationId);

    long countByConversationIdAndSenderIdNotAndReadFalse(Long conversationId, Long studentId);

    @Modifying
    @Query("""
            UPDATE Message m SET m.read = true
            WHERE m.conversation.id = :conversationId
              AND m.sender.id <> :studentId
              AND m.read = false
            """)
    int markMessagesAsRead(@Param("conversationId") Long conversationId, @Param("studentId") Long studentId);
}
