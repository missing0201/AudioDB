package com.pm.messagingservice.repository;

import com.pm.messagingservice.model.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderByIdDesc(Long conversationId, Pageable pageable);

    List<Message> findByConversationIdAndIdLessThanOrderByIdDesc(Long conversationId, Long beforeId,
                                                                 Pageable pageable);

    Optional<Message> findFirstByConversationIdOrderByIdDesc(Long conversationId);

    long countByConversationIdAndSenderIdNot(Long conversationId, String senderId);

    long countByConversationIdAndSenderIdNotAndCreatedAtAfter(Long conversationId, String senderId,
                                                              Instant after);
}