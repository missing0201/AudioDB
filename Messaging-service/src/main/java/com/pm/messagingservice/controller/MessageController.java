package com.pm.messagingservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.messagingservice.dto.request.SendMessageRequest;
import com.pm.messagingservice.dto.request.StartConversationRequest;
import com.pm.messagingservice.dto.response.ConversationResponse;
import com.pm.messagingservice.dto.response.MessageResponse;
import com.pm.messagingservice.service.ConversationService;
import com.pm.messagingservice.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
@PreAuthorize("isAuthenticated()")
public class MessageController {

    private final ConversationService conversations;
    private final MessageService messages;

    public MessageController(ConversationService conversations, MessageService messages) {
        this.conversations = conversations;
        this.messages = messages;
    }

    /** Opens (or returns) the conversation with another user. */
    @PostMapping("/conversations")
    public ConversationResponse start(@Valid @RequestBody StartConversationRequest body,
                                      @AuthenticationPrincipal Jwt jwt) {
        return conversations.startOrGet(CurrentUser.id(jwt), body.otherUserId());
    }

    @GetMapping("/conversations")
    public List<ConversationResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return conversations.mine(CurrentUser.id(jwt));
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageResponse> list(@PathVariable Long id,
                                      @RequestParam(required = false) Long beforeId,
                                      @RequestParam(defaultValue = "30") int limit,
                                      @AuthenticationPrincipal Jwt jwt) {
        return messages.list(id, CurrentUser.id(jwt), beforeId, limit);
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<MessageResponse> send(@PathVariable Long id,
                                                @Valid @RequestBody SendMessageRequest body,
                                                @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messages.send(id, body, CurrentUser.id(jwt)));
    }

    @PostMapping("/conversations/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        conversations.markRead(id, CurrentUser.id(jwt));
        return ResponseEntity.noContent().build();
    }
}