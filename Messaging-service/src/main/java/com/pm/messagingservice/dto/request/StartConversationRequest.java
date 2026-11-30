package com.pm.messagingservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public record StartConversationRequest(@NotBlank String otherUserId) {}