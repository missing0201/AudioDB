package com.pm.messagingservice.service;

import com.pm.messagingservice.dto.response.ConversationResponse;
import com.pm.messagingservice.dto.response.MessageResponse;
import com.pm.messagingservice.exception.ConversationNotFoundException;
import com.pm.messagingservice.exception.InvalidMessageException;
import com.pm.messagingservice.model.Conversation;
import com.pm.messagingservice.model.ConversationType;
import com.pm.messagingservice.model.Message;
import com.pm.messagingservice.model.Participant;
import com.pm.messagingservice.repository.ConversationRepository;
import com.pm.messagingservice.repository.MessageRepository;
import com.pm.messagingservice.repository.ParticipantRepository;
import com.pm.messagingservice.util.DirectKey;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversations;
    private final ParticipantRepository participants;
    private final MessageRepository messages;
    private final TransactionTemplate tx;

    public ConversationService(ConversationRepository conversations, ParticipantRepository participants,
                               MessageRepository messages, TransactionTemplate tx) {
        this.conversations = conversations;
        this.participants = participants;
        this.messages = messages;
        this.tx = tx;
    }

    /** Returns the existing conversation between the two users, or creates it. */
    public ConversationResponse startOrGet(String me, String other) {
        if (me.equals(other)) throw new InvalidMessageException("You cannot message yourself");

        String key = DirectKey.of(me, other);
        Conversation conversation = conversations.findByDirectKey(key).orElse(null);
        if (conversation == null) {
            try {
                conversation = tx.execute(status -> createConversation(key, me, other));
            } catch (DataIntegrityViolationException e) {
                conversation = conversations.findByDirectKey(key).orElseThrow(() -> e);
            }
        }
        return build(conversation, me);
    }

    private Conversation createConversation(String key, String me, String other) {
        Conversation c = new Conversation();
        c.setType(ConversationType.DIRECT);
        c.setDirectKey(key);
        c = conversations.saveAndFlush(c);
        participants.save(new Participant(c.getId(), me));
        participants.save(new Participant(c.getId(), other));
        return c;
    }

    /** My conversations, most recent activity first. */
    @Transactional(readOnly = true)
    public List<ConversationResponse> mine(String me) {
        return participants.findByUserId(me).stream()
                .map(p -> conversations.findById(p.getConversationId()).orElse(null))
                .filter(c -> c != null)
                .map(c -> build(c, me))
                .sorted(Comparator.comparing(
                        (ConversationResponse r) -> r.lastMessage() == null ? 0L : r.lastMessage().id())
                        .reversed())
                .toList();
    }

    @Transactional
    public void markRead(Long conversationId, String me) {
        Participant p = participants.findByConversationIdAndUserId(conversationId, me)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));
        p.setLastReadAt(Instant.now());
    }

    private ConversationResponse build(Conversation c, String me) {
        List<Participant> all = participants.findByConversationId(c.getId());
        Participant mine = all.stream().filter(p -> p.getUserId().equals(me)).findFirst()
                .orElseThrow(() -> new ConversationNotFoundException(c.getId()));
        String other = all.stream().map(Participant::getUserId)
                .filter(id -> !id.equals(me)).findFirst().orElse(null);

        Message last = messages.findFirstByConversationIdOrderByIdDesc(c.getId()).orElse(null);
        long unread = mine.getLastReadAt() == null
                ? messages.countByConversationIdAndSenderIdNot(c.getId(), me)
                : messages.countByConversationIdAndSenderIdNotAndCreatedAtAfter(
                        c.getId(), me, mine.getLastReadAt());

        return new ConversationResponse(c.getId(), other,
                last == null ? null : MessageResponse.from(last), unread, c.getCreatedAt());
    }
}