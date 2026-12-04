package com.fintrack.util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Provides input validation, currency formatting, and secure password hashing utilities.
 */
public final class ValidationUtil {

    private static final Pattern FULL_NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,98}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{4,30}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[A-Za-z0-9]{6,20}$");

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int SALT_BYTES = 16;

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidFullName(String fullName) {
        return !isBlank(fullName) && FULL_NAME_PATTERN.matcher(fullName.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return !isBlank(username) && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && !password.trim().isEmpty();
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return !isBlank(accountNumber) && ACCOUNT_NUMBER_PATTERN.matcher(accountNumber.trim()).matches();
    }

    /**
     * Parses a monetary string and ensures it is strictly positive with at most 2 decimal places.
     */
    public static BigDecimal parsePositiveAmount(String amountText) {
        if (isBlank(amountText)) {
            throw new IllegalArgumentException("Please enter an amount.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid numeric amount.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        return amount;
    }

    /**
     * Parses an optional initial deposit amount (allows 0 or positive values up to 2 decimal places).
     */
    public static BigDecimal parseNonNegativeAmount(String amountText) {
        if (isBlank(amountText)) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid numeric initial deposit.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        return amount;
    }

    /**
     * Formats a BigDecimal balance into a clean currency string.
     */
    public static String formatCurrency(BigDecimal amount) {
        BigDecimal safeAmount = amount != null ? amount : BigDecimal.ZERO;
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        return formatter.format(safeAmount);
    }

    /**
     * Hashes a plain-text password using a random 16-byte salt and SHA-256.
     * Format: saltHex:hashHex
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        String saltHex = bytesToHex(salt);
        String hashHex = sha256Hex(saltHex + plainPassword);
        return saltHex + ":" + hashHex;
    }

    /**
     * Verifies a plain-text password against a stored salted SHA-256 hash
     * (or plain SHA-256 hex digest for pre-seeded SQL records).
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || isBlank(storedHash)) {
            return false;
        }
        String candidateHex;
        String expectedHex;
        if (storedHash.contains(":")) {
            String[] parts = storedHash.split(":", 2);
            if (parts.length != 2) {
                return false;
            }
            candidateHex = sha256Hex(parts[0] + plainPassword);
            expectedHex = parts[1];
        } else {
            candidateHex = sha256Hex(plainPassword);
            expectedHex = storedHash;
        }
        return MessageDigest.isEqual(
                candidateHex.getBytes(StandardCharsets.UTF_8),
                expectedHex.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable in this JVM.", ex);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
