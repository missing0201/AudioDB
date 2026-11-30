package com.pm.messagingservice.dto.response;

import com.pm.messagingservice.model.AttachmentType;
import com.pm.messagingservice.model.Message;

import java.time.Instant;

public record MessageResponse(Long id, Long conversationId, String senderId, String body,
                              Card card, Instant createdAt) {

    public record Card(Long listingId, String title, String price, String thumbUrl) {}

    public static MessageResponse from(Message m) {
        Card card = null;
        if (m.getAttachmentType() == AttachmentType.LISTING) {
            card = new Card(
                    Long.valueOf(m.getAttachmentRef()),
                    m.getAttachmentTitle(),
                    m.getAttachmentPrice(),
                    m.getAttachmentImage() == null ? null : "/api/media/" + m.getAttachmentImage() + "?size=thumb");
        }
        return new MessageResponse(m.getId(), m.getConversationId(), m.getSenderId(), m.getBody(),
                card, m.getCreatedAt());
    }
}