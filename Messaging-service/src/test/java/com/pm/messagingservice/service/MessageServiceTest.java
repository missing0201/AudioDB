package com.pm.messagingservice.service;

import com.pm.messagingservice.client.MarketClient;
import com.pm.messagingservice.dto.request.SendMessageRequest;
import com.pm.messagingservice.dto.response.MessageResponse;
import com.pm.messagingservice.exception.ConversationNotFoundException;
import com.pm.messagingservice.model.Message;
import com.pm.messagingservice.model.Participant;
import com.pm.messagingservice.repository.MessageRepository;
import com.pm.messagingservice.repository.ParticipantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock ParticipantRepository participants;
    @Mock MessageRepository messages;
    @Mock MarketClient market;
    @InjectMocks MessageService service;

    @Test
    void nonParticipantCannotSend() {
        when(participants.findByConversationIdAndUserId(1L, "stranger")).thenReturn(Optional.empty());

        assertThrows(ConversationNotFoundException.class,
                () -> service.send(1L, new SendMessageRequest("hi", null), "stranger"));
        verify(messages, never()).save(any());
    }

    @Test
    void listingCardIsSnapshottedIntoTheMessage() {
        UUID photo = UUID.randomUUID();
        when(participants.findByConversationIdAndUserId(1L, "me"))
                .thenReturn(Optional.of(new Participant(1L, "me")));
        when(market.listing(5L)).thenReturn(new MarketClient.ListingInfo(
                5L, new MarketClient.ListingInfo.Product("Sennheiser", "HD 600"),
                "129.99", "USD", List.of(new MarketClient.ListingInfo.Photo(photo))));
        when(messages.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));

        MessageResponse sent = service.send(1L, new SendMessageRequest("Still available?", 5L), "me");

        assertEquals(5L, sent.card().listingId());
        assertEquals("Sennheiser HD 600", sent.card().title());
        assertEquals("129.99 USD", sent.card().price());
        assertTrue(sent.card().thumbUrl().contains(photo.toString()));
    }

    @Test
    void plainMessageHasNoCard() {
        when(participants.findByConversationIdAndUserId(1L, "me"))
                .thenReturn(Optional.of(new Participant(1L, "me")));
        when(messages.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));

        MessageResponse sent = service.send(1L, new SendMessageRequest("Hello", null), "me");

        assertNull(sent.card());
        verifyNoInteractions(market);
    }
}