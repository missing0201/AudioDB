package com.pm.messagingservice.repository;

import com.pm.messagingservice.model.Participant;
import com.pm.messagingservice.model.ParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository extends JpaRepository<Participant, ParticipantId> {
    List<Participant> findByUserId(String userId);
    List<Participant> findByConversationId(Long conversationId);
    Optional<Participant> findByConversationIdAndUserId(Long conversationId, String userId);
}