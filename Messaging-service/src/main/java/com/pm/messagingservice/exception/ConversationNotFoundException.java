package com.pm.messagingservice.exception;

public class ConversationNotFoundException extends RuntimeException {  // 404 (also for non-participants)
    public ConversationNotFoundException(Long id) { super("Conversation " + id + " not found"); }
}