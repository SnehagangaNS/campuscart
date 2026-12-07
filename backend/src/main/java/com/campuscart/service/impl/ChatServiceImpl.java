package com.campuscart.service.impl;

import com.campuscart.dto.ConversationDto;
import com.campuscart.dto.CreateConversationRequest;
import com.campuscart.dto.MessageDto;
import com.campuscart.dto.SendMessageRequest;
import com.campuscart.entity.*;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.*;
import com.campuscart.service.ChatService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final ProductRepository productRepository;
    private final StudentRepository studentRepository;
    private final EntityMapper entityMapper;

    public ChatServiceImpl(
            ConversationRepository conversationRepository,
            ConversationParticipantRepository participantRepository,
            MessageRepository messageRepository,
            ProductRepository productRepository,
            StudentRepository studentRepository,
            EntityMapper entityMapper) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.messageRepository = messageRepository;
        this.productRepository = productRepository;
        this.studentRepository = studentRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationDto> getMyConversations(Long studentId) {
        List<Conversation> conversations = conversationRepository.findByParticipantStudentId(studentId);
        List<ConversationDto> result = new ArrayList<>();
        for (Conversation conversation : conversations) {
            result.add(toConversationDto(conversation, studentId));
        }
        return result;
    }

    @Override
    @Transactional
    public ConversationDto startOrGetConversation(Long studentId, CreateConversationRequest request) {
        Student initiator = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
        Product product = productRepository.findByIdWithDetails(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        Student seller = product.getSeller();
        if (seller.getId().equals(studentId)) {
            throw new BadRequestException("You cannot start a chat on your own product listing.");
        }

        Conversation conversation = conversationRepository
                .findByProductAndParticipants(product.getId(), initiator.getId(), seller.getId())
                .orElseGet(() -> {
                    Conversation created = new Conversation();
                    created.setProduct(product);

                    ConversationParticipant buyerPart = new ConversationParticipant();
                    buyerPart.setStudent(initiator);
                    created.addParticipant(buyerPart);

                    ConversationParticipant sellerPart = new ConversationParticipant();
                    sellerPart.setStudent(seller);
                    created.addParticipant(sellerPart);

                    return conversationRepository.save(created);
                });

        if (StringUtils.hasText(request.getInitialMessage())) {
            Message msg = new Message();
            msg.setConversation(conversation);
            msg.setSender(initiator);
            msg.setContent(request.getInitialMessage().trim());
            msg.setRead(false);
            messageRepository.save(msg);
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationRepository.save(conversation);
        }

        return toConversationDto(conversation, studentId);
    }

    @Override
    @Transactional
    public List<MessageDto> getConversationMessages(Long studentId, Long conversationId) {
        verifyParticipant(conversationId, studentId);

        messageRepository.markMessagesAsRead(conversationId, studentId);
        participantRepository.findByConversationIdAndStudentId(conversationId, studentId)
                .ifPresent(p -> {
                    p.setLastReadAt(LocalDateTime.now());
                    participantRepository.save(p);
                });

        List<Message> messages = messageRepository.findByConversationIdWithSender(conversationId);
        List<MessageDto> result = new ArrayList<>();
        for (Message message : messages) {
            result.add(entityMapper.toMessageDto(message));
        }
        return result;
    }

    @Override
    @Transactional
    public MessageDto sendMessage(Long studentId, Long conversationId, SendMessageRequest request) {
        verifyParticipant(conversationId, studentId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found."));
        Student sender = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(request.getContent().trim());
        message.setRead(false);
        Message saved = messageRepository.save(message);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return entityMapper.toMessageDto(saved);
    }

    private void verifyParticipant(Long conversationId, Long studentId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new ResourceNotFoundException("Conversation not found.");
        }
        if (!participantRepository.existsByConversationIdAndStudentId(conversationId, studentId)) {
            throw new ForbiddenException("You do not have access to this conversation.");
        }
    }

    private ConversationDto toConversationDto(Conversation conversation, Long currentStudentId) {
        ConversationDto dto = new ConversationDto();
        dto.setId(conversation.getId());
        dto.setProductId(conversation.getProduct().getId());
        dto.setProductTitle(conversation.getProduct().getTitle());

        String primaryImage = conversation.getProduct().getImages().stream()
                .filter(ProductImage::isPrimary)
                .map(ProductImage::getImageUrl)
                .findFirst()
                .orElseGet(() -> conversation.getProduct().getImages().stream()
                        .map(ProductImage::getImageUrl)
                        .findFirst()
                        .orElse(null));
        dto.setProductImageUrl(primaryImage);

        conversation.getParticipants().stream()
                .map(ConversationParticipant::getStudent)
                .filter(s -> !s.getId().equals(currentStudentId))
                .findFirst()
                .ifPresent(other -> {
                    dto.setOtherStudentId(other.getId());
                    dto.setOtherStudentName(other.getFullName());
                    dto.setOtherStudentDepartment(other.getDepartment());
                });

        messageRepository.findTopByConversationIdOrderByCreatedAtDescIdDesc(conversation.getId())
                .ifPresent(last -> {
                    dto.setLastMessage(last.getContent());
                    dto.setLastMessageAt(last.getCreatedAt());
                });

        dto.setUnreadCount(messageRepository.countByConversationIdAndSenderIdNotAndReadFalse(
                conversation.getId(), currentStudentId));
        dto.setUpdatedAt(conversation.getUpdatedAt());
        return dto;
    }
}
