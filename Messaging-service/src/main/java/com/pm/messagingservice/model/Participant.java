package com.pm.messagingservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "conversation_participant")
@IdClass(ParticipantId.class)
@Getter
@Setter
@NoArgsConstructor
public class Participant {

    @Id
    @Column(name = "conversation_id")
    private Long conversationId;

    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "last_read_at")
    private Instant lastReadAt;

    public Participant(Long conversationId, String userId) {
        this.conversationId = conversationId;
        this.userId = userId;
    }
}