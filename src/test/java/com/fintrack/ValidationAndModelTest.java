package com.fintrack;

import com.fintrack.dao.UserDAO;
import com.fintrack.model.Transaction;
import com.fintrack.model.User;
import com.fintrack.service.AuthenticationService;
import com.fintrack.service.BankingService;
import com.fintrack.util.AccountNumberGenerator;
import com.fintrack.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationAndModelTest {

    @Test
    void testSaltedPasswordHashingAndVerification() {
        String hash1 = ValidationUtil.hashPassword("Secret@123");
        String hash2 = ValidationUtil.hashPassword("Secret@123");

        assertNotEquals(hash1, hash2, "Salted hashes for identical passwords should differ");
        assertTrue(ValidationUtil.verifyPassword("Secret@123", hash1));
        assertTrue(ValidationUtil.verifyPassword("Secret@123", hash2));
        assertFalse(ValidationUtil.verifyPassword("WrongPass", hash1));
    }

    @Test
    void testPlainSha256SeedCompatibility() {
        // Matches MySQL SHA2('Password@123', 256) used in sql/fintrack_schema.sql
        String mysqlSha256 = "ff7bd97b1a7789ddd2775122fd6817f3173672da9f802ceec57f284325bf589f";
        assertTrue(ValidationUtil.verifyPassword("Password@123", mysqlSha256));
        assertFalse(ValidationUtil.verifyPassword("WrongPass", mysqlSha256));
    }

    @Test
    void testInputValidators() {
        assertTrue(ValidationUtil.isValidFullName("Aarav Sharma"));
        assertFalse(ValidationUtil.isValidFullName("12345"));

        assertTrue(ValidationUtil.isValidEmail("user@fintrack.com"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));

        assertTrue(ValidationUtil.isValidPhone("+919876543210"));
        assertFalse(ValidationUtil.isValidPhone("12345"));

        assertTrue(ValidationUtil.isValidUsername("aarav_01"));
        assertFalse(ValidationUtil.isValidUsername("ab"));

        assertTrue(ValidationUtil.isValidPassword("Pass123"));
        assertFalse(ValidationUtil.isValidPassword("123"));
    }

    @Test
    void testPositiveAmountParsing() {
        assertEquals(new BigDecimal("250.50"), ValidationUtil.parsePositiveAmount("250.50"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveAmount("0"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveAmount("-50"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveAmount("12.345"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveAmount("abc"));
    }

    @Test
    void testAccountNumberGeneratorFormatAndUniqueness() {
        Set<String> generated = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String acc = AccountNumberGenerator.generate();
            assertTrue(acc.matches("^FT\\d{10}$"));
            generated.add(acc);
        }
        assertEquals(100, generated.size());
    }

    @Test
    void testTransactionSenderAndRecipientResolution() {
        Transaction deposit = new Transaction("FT1000000001", Transaction.TYPE_DEPOSIT,
                new BigDecimal("500.00"), "Cash deposit", Transaction.STATUS_SUCCESS);
        assertEquals("-", deposit.getSenderAccount());
        assertEquals("FT1000000001", deposit.getRecipientAccount());

        Transaction withdrawal = new Transaction("FT1000000001", Transaction.TYPE_WITHDRAWAL,
                new BigDecimal("200.00"), "ATM withdrawal", Transaction.STATUS_SUCCESS);
        assertEquals("FT1000000001", withdrawal.getSenderAccount());
        assertEquals("-", withdrawal.getRecipientAccount());

        Transaction transferOut = new Transaction("FT1000000001", Transaction.TYPE_TRANSFER_OUT,
                new BigDecimal("300.00"), "Transfer to FT1000000003 | Rent", Transaction.STATUS_SUCCESS);
        assertEquals("FT1000000001", transferOut.getSenderAccount());
        assertEquals("FT1000000003", transferOut.getRecipientAccount());

        Transaction transferIn = new Transaction("FT1000000003", Transaction.TYPE_TRANSFER_IN,
                new BigDecimal("300.00"), "Transfer from FT1000000001 | Rent", Transaction.STATUS_SUCCESS);
        assertEquals("FT1000000001", transferIn.getSenderAccount());
        assertEquals("FT1000000003", transferIn.getRecipientAccount());
    }

    @Test
    void testAuthenticationServiceRegistrationAndLogin() throws SQLException {
        InMemoryUserDAO inMemoryUserDAO = new InMemoryUserDAO();
        AuthenticationService authService = new AuthenticationService(inMemoryUserDAO);

        User created = authService.register(
                "Kiran Nair", "kiran@fintrack.com", "9876500001", "kiran_nair", "Strong@123"
        );
        assertTrue(created.getUserId() > 0);
        assertNotEquals("Strong@123", created.getPasswordHash());

        // Duplicate username and email must be rejected
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Another User", "other@fintrack.com", "9876500002", "kiran_nair", "Strong@123"));
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Another User", "kiran@fintrack.com", "9876500002", "other_user", "Strong@123"));

        // Valid login succeeds, wrong password fails
        User loggedIn = authService.login("kiran_nair", "Strong@123");
        assertEquals("Kiran Nair", loggedIn.getFullName());
        assertThrows(IllegalArgumentException.class, () -> authService.login("kiran_nair", "WrongPass"));
    }

    @Test
    void testBankingServiceValidationGuards() {
        BankingService bankingService = new BankingService();

        assertThrows(IllegalArgumentException.class,
                () -> bankingService.createAccount(1, "FIXED_DEPOSIT", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> bankingService.createAccount(1, "SAVINGS", new BigDecimal("-1.00")));
        assertThrows(IllegalArgumentException.class,
                () -> bankingService.deposit("FT1000000001", new BigDecimal("0.00"), "Zero"));
        assertThrows(IllegalArgumentException.class,
                () -> bankingService.withdraw(1, "FT1000000001", new BigDecimal("-10.00"), "Negative"));
        assertThrows(IllegalArgumentException.class,
                () -> bankingService.transfer(1, "FT1000000001", "FT1000000001", new BigDecimal("100.00"), "Self"));
    }

    private static class InMemoryUserDAO extends UserDAO {
        private final Map<String, User> byUsername = new HashMap<>();
        private final Set<String> emails = new HashSet<>();
        private int seq = 1;

        @Override
        public boolean existsByUsername(String username) {
            return byUsername.containsKey(username.trim().toLowerCase());
        }

        @Override
        public boolean existsByEmail(String email) {
            return emails.contains(email.trim().toLowerCase());
        }

        @Override
        public User save(User user) {
            user.setUserId(seq++);
            byUsername.put(user.getUsername().toLowerCase(), user);
            emails.add(user.getEmail().toLowerCase());
            return user;
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return Optional.ofNullable(byUsername.get(username.trim().toLowerCase()));
        }
    }
}
