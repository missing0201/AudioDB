package com.pm.messagingservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** listingId is optional: send it to attach a listing card to the message. */
public record SendMessageRequest(@NotBlank @Size(max = 4000) String body, Long listingId) {}