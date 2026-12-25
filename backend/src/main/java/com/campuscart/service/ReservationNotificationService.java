package com.campuscart.service;

import com.campuscart.entity.*;
import com.campuscart.repository.ConversationRepository;
import com.campuscart.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Reuses the existing Conversation/Message infrastructure to deliver persistent
 * reservation and queue lifecycle notifications without introducing a separate table.
 */
@Service
public class ReservationNotificationService {

    private static final String PREFIX = "[Campus Cart Update] ";
    private static final DateTimeFormatter UTC_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public ReservationNotificationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    public void notifyRequestAccepted(PurchaseRequest pr) {
        String expiryText = formatInstant(pr.getExpiresAt());
        String msg = String.format(
                "Your purchase request for \"%s\" was accepted! The item is reserved for you until %s. Please arrange campus pickup and confirm handover within 48 hours.",
                pr.getProduct().getTitle(), expiryText);
        // Seller is sender so the buyer sees an unread notification in Chats
        sendSystemMessage(pr.getProduct(), pr.getBuyer(), pr.getSeller(), pr.getSeller(), msg);
    }

    public void notifyBuyerPromoted(PurchaseRequest promoted) {
        String expiryText = formatInstant(promoted.getExpiresAt());
        String buyerMsg = String.format(
                "Good news! You have been automatically promoted from the waiting queue for \"%s\". It is now reserved for you until %s. Please coordinate pickup and confirm handover within 48 hours.",
                promoted.getProduct().getTitle(), expiryText);
        sendSystemMessage(promoted.getProduct(), promoted.getBuyer(), promoted.getSeller(), promoted.getSeller(), buyerMsg);

        String sellerMsg = String.format(
                "%s has been automatically promoted from the waiting queue for \"%s\". Their 48-hour reservation is active until %s.",
                promoted.getBuyer().getFullName(), promoted.getProduct().getTitle(), expiryText);
        sendSystemMessage(promoted.getProduct(), promoted.getBuyer(), promoted.getSeller(), promoted.getBuyer(), sellerMsg);
    }

    public void notifyRequestCancelled(
            PurchaseRequest cancelled,
            boolean cancelledBySeller,
            boolean wasActiveReservation,
            PurchaseRequest promotedNext) {
        String title = cancelled.getProduct().getTitle();
        if (cancelledBySeller) {
            String msg = String.format(
                    "The seller cancelled your reservation for \"%s\".",
                    title);
            sendSystemMessage(cancelled.getProduct(), cancelled.getBuyer(), cancelled.getSeller(), cancelled.getSeller(), msg);
            return;
        }

        StringBuilder sellerMsg = new StringBuilder();
        if (wasActiveReservation) {
            sellerMsg.append(String.format(
                    "%s cancelled their reservation for \"%s\".",
                    cancelled.getBuyer().getFullName(), title));
            if (promotedNext != null) {
                sellerMsg.append(String.format(
                        " %s (next in queue) has been automatically promoted.",
                        promotedNext.getBuyer().getFullName()));
            } else {
                sellerMsg.append(" No waiting buyers remain, so the listing is available again.");
            }
        } else {
            sellerMsg.append(String.format(
                    "%s cancelled their pending request for \"%s\".",
                    cancelled.getBuyer().getFullName(), title));
        }
        sendSystemMessage(cancelled.getProduct(), cancelled.getBuyer(), cancelled.getSeller(), cancelled.getBuyer(), sellerMsg.toString());
    }

    public void notifyExpiryWarning(PurchaseRequest pr, long warningHours) {
        String msg = String.format(
                "Reminder: Your reservation for \"%s\" expires on %s (within %d hours). Please complete the campus handover and confirm before it expires.",
                pr.getProduct().getTitle(), formatInstant(pr.getExpiresAt()), warningHours);
        sendSystemMessage(pr.getProduct(), pr.getBuyer(), pr.getSeller(), pr.getSeller(), msg);
    }

    public void notifyReservationExpired(PurchaseRequest expired, PurchaseRequest promotedNext) {
        String title = expired.getProduct().getTitle();
        String buyerMsg = String.format(
                "Your 48-hour reservation for \"%s\" has expired and been released.",
                title);
        sendSystemMessage(expired.getProduct(), expired.getBuyer(), expired.getSeller(), expired.getSeller(), buyerMsg);

        StringBuilder sellerMsg = new StringBuilder(String.format(
                "The 48-hour reservation for \"%s\" by %s expired.",
                title, expired.getBuyer().getFullName()));
        if (promotedNext != null) {
            sellerMsg.append(String.format(
                    " %s (next in queue) has been automatically promoted.",
                    promotedNext.getBuyer().getFullName()));
        } else {
            sellerMsg.append(" No waiting buyers remain, so the listing is available again.");
        }
        sendSystemMessage(expired.getProduct(), expired.getBuyer(), expired.getSeller(), expired.getBuyer(), sellerMsg.toString());
    }

    public void notifyTransactionCompleted(PurchaseRequest pr, int closedQueueCount) {
        String title = pr.getProduct().getTitle();
        String buyerMsg = String.format(
                "Transaction completed! Both parties confirmed the handover for \"%s\".",
                title);
        sendSystemMessage(pr.getProduct(), pr.getBuyer(), pr.getSeller(), pr.getSeller(), buyerMsg);

        StringBuilder sellerMsg = new StringBuilder(String.format(
                "Transaction completed! Both parties confirmed the handover for \"%s\".",
                title));
        if (closedQueueCount > 0) {
            sellerMsg.append(String.format(
                    " %d remaining waiting request(s) have been closed.",
                    closedQueueCount));
        }
        sendSystemMessage(pr.getProduct(), pr.getBuyer(), pr.getSeller(), pr.getBuyer(), sellerMsg.toString());
    }

    private void sendSystemMessage(Product product, Student buyer, Student seller, Student sender, String body) {
        Conversation conversation = conversationRepository
                .findByProductAndParticipants(product.getId(), buyer.getId(), seller.getId())
                .orElseGet(() -> {
                    Conversation created = new Conversation();
                    created.setProduct(product);

                    ConversationParticipant buyerPart = new ConversationParticipant();
                    buyerPart.setStudent(buyer);
                    created.addParticipant(buyerPart);

                    ConversationParticipant sellerPart = new ConversationParticipant();
                    sellerPart.setStudent(seller);
                    created.addParticipant(sellerPart);

                    return conversationRepository.save(created);
                });

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(PREFIX + body);
        message.setRead(false);
        messageRepository.save(message);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
    }

    private String formatInstant(Instant instant) {
        return instant == null ? "N/A" : UTC_FORMATTER.format(instant);
    }
}
