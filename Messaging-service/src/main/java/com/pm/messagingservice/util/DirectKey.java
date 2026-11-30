package com.pm.messagingservice.util;

public final class DirectKey {
    private DirectKey() {}

    /** User ids contain '|' (e.g. auth0|123), so a space separates the two ids. */
    public static String of(String userA, String userB) {
        return userA.compareTo(userB) <= 0 ? userA + " " + userB : userB + " " + userA;
    }
}