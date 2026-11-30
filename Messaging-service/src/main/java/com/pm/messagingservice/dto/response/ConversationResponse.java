package com.pm.messagingservice.dto.response;

import java.time.Instant;

public record ConversationResponse(Long id, String otherUserId, MessageResponse lastMessage,
                                   long unreadCount, Instant createdAt) {}