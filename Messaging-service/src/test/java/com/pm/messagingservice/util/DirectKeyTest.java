package com.pm.messagingservice.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectKeyTest {

    @Test
    void orderDoesNotMatter() {
        assertEquals(DirectKey.of("auth0|a", "auth0|b"), DirectKey.of("auth0|b", "auth0|a"));
    }

    @Test
    void differentPairsGiveDifferentKeys() {
        assertNotEquals(DirectKey.of("auth0|a", "auth0|b"), DirectKey.of("auth0|a", "auth0|c"));
    }
}