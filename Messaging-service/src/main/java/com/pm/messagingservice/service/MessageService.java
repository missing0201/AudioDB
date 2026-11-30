package com.pm.messagingservice.service;

import com.pm.messagingservice.client.MarketClient;
import com.pm.messagingservice.dto.request.SendMessageRequest;
import com.pm.messagingservice.dto.response.MessageResponse;
import com.pm.messagingservice.exception.ConversationNotFoundException;
import com.pm.messagingservice.model.AttachmentType;
import com.pm.messagingservice.model.Message;
import com.pm.messagingservice.repository.MessageRepository;
import com.pm.messagingservice.repository.ParticipantRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {

    private final ParticipantRepository participants;
    private final MessageRepository messages;
    private final MarketClient market;

    public MessageService(ParticipantRepository participants, MessageRepository messages, MarketClient market) {
        this.participants = participants;
        this.messages = messages;
        this.market = market;
    }

    public MessageResponse send(Long conversationId, SendMessageRequest request, String me) {
        requireParticipant(conversationId, me);

        Message m = new Message();
        m.setConversationId(conversationId);
        m.setSenderId(me);
        m.setBody(request.body().trim());

        if (request.listingId() != null) {
            MarketClient.ListingInfo listing = market.listing(request.listingId());
            m.setAttachmentType(AttachmentType.LISTING);
            m.setAttachmentRef(String.valueOf(listing.id()));
            m.setAttachmentTitle(truncate(listing.title(), 200));
            m.setAttachmentPrice(truncate(listing.price() + " " + listing.currency(), 40));
            m.setAttachmentImage(listing.firstPhoto());
        }
        return MessageResponse.from(messages.save(m));
    }

    /** Newest first. Pass the smallest id you already have as beforeId to load older messages. */
    @Transactional(readOnly = true)
    public List<MessageResponse> list(Long conversationId, String me, Long beforeId, int limit) {
        requireParticipant(conversationId, me);
        PageRequest page = PageRequest.of(0, Math.min(Math.max(limit, 1), 100));
        List<Message> found = beforeId == null
                ? messages.findByConversationIdOrderByIdDesc(conversationId, page)
                : messages.findByConversationIdAndIdLessThanOrderByIdDesc(conversationId, beforeId, page);
        return found.stream().map(MessageResponse::from).toList();
    }

    private void requireParticipant(Long conversationId, String me) {
        participants.findByConversationIdAndUserId(conversationId, me)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}