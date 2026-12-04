package com.fintrack.service;

import com.fintrack.config.DatabaseConnection;
import com.fintrack.dao.AccountDAO;
import com.fintrack.dao.TransactionDAO;
import com.fintrack.model.Account;
import com.fintrack.model.Transaction;
import com.fintrack.util.AccountNumberGenerator;
import com.fintrack.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Core banking operations service managing account creation, deposits, withdrawals,
 * atomic fund transfers, and balance enquiries.
 */
public class BankingService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public BankingService() {
        this(new AccountDAO(), new TransactionDAO());
    }

    public BankingService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    /**
     * Creates a new Savings or Current account with a unique generated account number.
     */
    public Account createAccount(int userId, String accountType, BigDecimal initialDeposit) throws SQLException {
        if (accountType == null) {
            throw new IllegalArgumentException("Please select an account type.");
        }
        String normalizedType = accountType.trim().toUpperCase();
        if (!Account.TYPE_SAVINGS.equals(normalizedType) && !Account.TYPE_CURRENT.equals(normalizedType)) {
            throw new IllegalArgumentException("Account type must be SAVINGS or CURRENT.");
        }

        BigDecimal openingBalance = initialDeposit != null ? initialDeposit : BigDecimal.ZERO;
        if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }

        String accountNumber = generateUniqueAccountNumber();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Account account = new Account(userId, accountNumber, normalizedType, openingBalance);
                Account savedAccount = accountDAO.save(conn, account);

                if (openingBalance.compareTo(BigDecimal.ZERO) > 0) {
                    Transaction initialTx = new Transaction(
                            savedAccount.getAccountNumber(),
                            Transaction.TYPE_DEPOSIT,
                            openingBalance,
                            "Opening account deposit",
                            Transaction.STATUS_SUCCESS
                    );
                    transactionDAO.save(conn, initialTx);
                }

                conn.commit();
                return savedAccount;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    public List<Account> getUserAccounts(int userId) throws SQLException {
        return accountDAO.findByUserId(userId);
    }

    public Account getAccountDetails(String accountNumber) throws SQLException {
        if (!ValidationUtil.isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Please enter a valid account number.");
        }
        return accountDAO.findByAccountNumber(accountNumber.trim())
                .orElseThrow(() -> new IllegalArgumentException("Account number '" + accountNumber.trim() + "' was not found."));
    }

    public BigDecimal getBalance(String accountNumber) throws SQLException {
        return getAccountDetails(accountNumber).getBalance();
    }

    /**
     * Deposits a positive amount into the specified account and records the transaction.
     */
    public BigDecimal deposit(String accountNumber, BigDecimal amount, String description) throws SQLException {
        validateAccountAndPositiveAmount(accountNumber, amount);
        String cleanAccount = accountNumber.trim();
        String note = ValidationUtil.isBlank(description) ? "Cash deposit" : description.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.findByAccountNumberForUpdate(conn, cleanAccount)
                        .orElseThrow(() -> new IllegalArgumentException("Account number '" + cleanAccount + "' does not exist."));

                BigDecimal newBalance = account.getBalance().add(amount);
                accountDAO.updateBalance(conn, cleanAccount, newBalance);

                Transaction tx = new Transaction(
                        cleanAccount,
                        Transaction.TYPE_DEPOSIT,
                        amount,
                        note,
                        Transaction.STATUS_SUCCESS
                );
                transactionDAO.save(conn, tx);

                conn.commit();
                return newBalance;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    /**
     * Withdraws a positive amount from an account owned by the logged-in user,
     * ensuring the balance never drops below zero.
     */
    public BigDecimal withdraw(int requestingUserId, String accountNumber, BigDecimal amount, String description)
            throws SQLException {
        validateAccountAndPositiveAmount(accountNumber, amount);
        String cleanAccount = accountNumber.trim();
        String note = ValidationUtil.isBlank(description) ? "Cash withdrawal" : description.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Account account = accountDAO.findByAccountNumberForUpdate(conn, cleanAccount)
                        .orElseThrow(() -> new IllegalArgumentException("Account number '" + cleanAccount + "' does not exist."));

                if (account.getUserId() != requestingUserId) {
                    throw new SecurityException("You can only withdraw from your own bank account.");
                }

                if (account.getBalance().compareTo(amount) < 0) {
                    throw new IllegalStateException(
                            "Insufficient balance. Available balance: " + ValidationUtil.formatCurrency(account.getBalance())
                    );
                }

                BigDecimal newBalance = account.getBalance().subtract(amount);
                accountDAO.updateBalance(conn, cleanAccount, newBalance);

                Transaction tx = new Transaction(
                        cleanAccount,
                        Transaction.TYPE_WITHDRAWAL,
                        amount,
                        note,
                        Transaction.STATUS_SUCCESS
                );
                transactionDAO.save(conn, tx);

                conn.commit();
                return newBalance;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    /**
     * Transfers funds between two accounts inside a single atomic database transaction
     * and records both sender and recipient entries.
     */
    public BigDecimal transfer(int requestingUserId, String senderAccountNumber, String recipientAccountNumber,
                               BigDecimal amount, String remarks) throws SQLException {
        if (!ValidationUtil.isValidAccountNumber(senderAccountNumber)) {
            throw new IllegalArgumentException("Please enter a valid sender account number.");
        }
        if (!ValidationUtil.isValidAccountNumber(recipientAccountNumber)) {
            throw new IllegalArgumentException("Please enter a valid recipient account number.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        String senderAcc = senderAccountNumber.trim();
        String recipientAcc = recipientAccountNumber.trim();

        if (senderAcc.equalsIgnoreCase(recipientAcc)) {
            throw new IllegalArgumentException("Sender and recipient account numbers cannot be the same.");
        }

        String extraNote = ValidationUtil.isBlank(remarks) ? "" : " | " + remarks.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // Lock rows in deterministic order to prevent deadlocks
                Account firstLocked;
                Account secondLocked;
                if (senderAcc.compareToIgnoreCase(recipientAcc) < 0) {
                    firstLocked = accountDAO.findByAccountNumberForUpdate(conn, senderAcc).orElse(null);
                    secondLocked = accountDAO.findByAccountNumberForUpdate(conn, recipientAcc).orElse(null);
                } else {
                    secondLocked = accountDAO.findByAccountNumberForUpdate(conn, recipientAcc).orElse(null);
                    firstLocked = accountDAO.findByAccountNumberForUpdate(conn, senderAcc).orElse(null);
                }

                Account sender = (firstLocked != null && firstLocked.getAccountNumber().equalsIgnoreCase(senderAcc))
                        ? firstLocked : secondLocked;
                Account recipient = (secondLocked != null && secondLocked.getAccountNumber().equalsIgnoreCase(recipientAcc))
                        ? secondLocked : firstLocked;

                if (sender == null) {
                    throw new IllegalArgumentException("Sender account '" + senderAcc + "' was not found.");
                }
                if (sender.getUserId() != requestingUserId) {
                    throw new SecurityException("You can only transfer funds from your own bank account.");
                }
                if (recipient == null) {
                    throw new IllegalArgumentException("Invalid recipient account number: '" + recipientAcc + "' does not exist.");
                }
                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new IllegalStateException(
                            "Insufficient balance in sender account. Available: "
                                    + ValidationUtil.formatCurrency(sender.getBalance())
                    );
                }

                BigDecimal updatedSenderBalance = sender.getBalance().subtract(amount);
                BigDecimal updatedRecipientBalance = recipient.getBalance().add(amount);

                accountDAO.updateBalance(conn, sender.getAccountNumber(), updatedSenderBalance);
                accountDAO.updateBalance(conn, recipient.getAccountNumber(), updatedRecipientBalance);

                Transaction debitTx = new Transaction(
                        sender.getAccountNumber(),
                        Transaction.TYPE_TRANSFER_OUT,
                        amount,
                        "Transfer to " + recipient.getAccountNumber() + extraNote,
                        Transaction.STATUS_SUCCESS
                );
                Transaction creditTx = new Transaction(
                        recipient.getAccountNumber(),
                        Transaction.TYPE_TRANSFER_IN,
                        amount,
                        "Transfer from " + sender.getAccountNumber() + extraNote,
                        Transaction.STATUS_SUCCESS
                );

                transactionDAO.save(conn, debitTx);
                transactionDAO.save(conn, creditTx);

                conn.commit();
                return updatedSenderBalance;
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        }
    }

    private String generateUniqueAccountNumber() throws SQLException {
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = AccountNumberGenerator.generate();
            if (!accountDAO.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new SQLException("Unable to generate a unique account number. Please try again.");
    }

    private void validateAccountAndPositiveAmount(String accountNumber, BigDecimal amount) {
        if (!ValidationUtil.isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Please enter a valid account number.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommitQuietly(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ignored) {
        }
    }
}
