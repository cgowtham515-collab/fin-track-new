package com.fintrack.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a banking transaction record stored in the transactions table.
 */
public class Transaction {

    public static final String TYPE_DEPOSIT = "DEPOSIT";
    public static final String TYPE_WITHDRAWAL = "WITHDRAWAL";
    public static final String TYPE_TRANSFER_OUT = "TRANSFER_OUT";
    public static final String TYPE_TRANSFER_IN = "TRANSFER_IN";

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private int transactionId;
    private String accountNumber;
    private String transactionType;
    private BigDecimal amount;
    private Timestamp transactionDate;
    private String description;
    private String status;

    public Transaction() {
    }

    public Transaction(String accountNumber, String transactionType, BigDecimal amount, String description, String status) {
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.status = status;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Timestamp getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Timestamp transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Resolves the sender account number for display in transaction history.
     */
    public String getSenderAccount() {
        if (TYPE_WITHDRAWAL.equalsIgnoreCase(transactionType)
                || TYPE_TRANSFER_OUT.equalsIgnoreCase(transactionType)) {
            return accountNumber;
        }
        if (TYPE_TRANSFER_IN.equalsIgnoreCase(transactionType)) {
            return extractCounterpartyAccount("Transfer from ");
        }
        return "-";
    }

    /**
     * Resolves the recipient account number when applicable for display in transaction history.
     */
    public String getRecipientAccount() {
        if (TYPE_DEPOSIT.equalsIgnoreCase(transactionType)
                || TYPE_TRANSFER_IN.equalsIgnoreCase(transactionType)) {
            return accountNumber;
        }
        if (TYPE_TRANSFER_OUT.equalsIgnoreCase(transactionType)) {
            return extractCounterpartyAccount("Transfer to ");
        }
        return "-";
    }

    private String extractCounterpartyAccount(String prefix) {
        if (description == null) {
            return "-";
        }
        int idx = description.indexOf(prefix);
        if (idx < 0) {
            return "-";
        }
        String remainder = description.substring(idx + prefix.length()).trim();
        int spaceIdx = remainder.indexOf(' ');
        int pipeIdx = remainder.indexOf('|');
        int endIdx = remainder.length();
        if (spaceIdx > 0) {
            endIdx = Math.min(endIdx, spaceIdx);
        }
        if (pipeIdx > 0) {
            endIdx = Math.min(endIdx, pipeIdx);
        }
        String extracted = remainder.substring(0, endIdx).trim();
        return extracted.isEmpty() ? "-" : extracted;
    }
}
