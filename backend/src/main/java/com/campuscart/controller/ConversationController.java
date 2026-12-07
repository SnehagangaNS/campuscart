package com.campuscart.controller;

import com.campuscart.dto.ConversationDto;
import com.campuscart.dto.CreateConversationRequest;
import com.campuscart.dto.MessageDto;
import com.campuscart.dto.SendMessageRequest;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ChatService chatService;

    public ConversationController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<List<ConversationDto>> getConversations() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(chatService.getMyConversations(studentId));
    }

    @PostMapping
    public ResponseEntity<ConversationDto> createOrGetConversation(
            @Valid @RequestBody CreateConversationRequest request) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.startOrGetConversation(studentId, request));
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<List<MessageDto>> getMessages(@PathVariable Long id) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(chatService.getConversationMessages(studentId, id));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<MessageDto> sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody SendMessageRequest request) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.sendMessage(studentId, id, request));
    }
}
