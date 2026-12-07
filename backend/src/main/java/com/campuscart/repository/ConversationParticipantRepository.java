package com.campuscart.repository;

import com.campuscart.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {
    boolean existsByConversationIdAndStudentId(Long conversationId, Long studentId);
    Optional<ConversationParticipant> findByConversationIdAndStudentId(Long conversationId, Long studentId);
}
