package com.pm.messagingservice.model;

import java.io.Serializable;
import java.util.Objects;

public class ParticipantId implements Serializable {
    private Long conversationId;
    private String userId;

    public ParticipantId() {}

    public ParticipantId(Long conversationId, String userId) {
        this.conversationId = conversationId;
        this.userId = userId;
    }

    @Override public boolean equals(Object o) {
        return o instanceof ParticipantId p
                && Objects.equals(conversationId, p.conversationId) && Objects.equals(userId, p.userId);
    }
    @Override public int hashCode() { return Objects.hash(conversationId, userId); }
}