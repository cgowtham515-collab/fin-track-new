package com.fintrack.util;

import java.security.SecureRandom;

/**
 * Generates unique FinTrack bank account numbers.
 */
public final class AccountNumberGenerator {

    private static final String PREFIX = "FT";
    private static final SecureRandom RANDOM = new SecureRandom();

    private AccountNumberGenerator() {
    }

    /**
     * Generates a 12-character account number in the format FT + 10 digits (e.g., FT1048295103).
     */
    public static String generate() {
        long number = 1_000_000_000L + (Math.abs(RANDOM.nextLong()) % 9_000_000_000L);
        return PREFIX + number;
    }
}
