package com.campuscart.service;

import com.campuscart.dto.ConversationDto;
import com.campuscart.dto.CreateConversationRequest;
import com.campuscart.dto.MessageDto;
import com.campuscart.dto.SendMessageRequest;

import java.util.List;

public interface ChatService {
    List<ConversationDto> getMyConversations(Long studentId);
    ConversationDto startOrGetConversation(Long buyerId, CreateConversationRequest request);
    List<MessageDto> getConversationMessages(Long studentId, Long conversationId);
    MessageDto sendMessage(Long studentId, Long conversationId, SendMessageRequest request);
}
