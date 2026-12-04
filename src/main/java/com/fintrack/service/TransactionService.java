package com.fintrack.service;

import com.fintrack.dao.TransactionDAO;
import com.fintrack.model.Transaction;
import com.fintrack.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * Service for querying account and customer transaction history.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO;

    public TransactionService() {
        this(new TransactionDAO());
    }

    public TransactionService(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public List<Transaction> getAccountTransactions(String accountNumber) throws SQLException {
        if (!ValidationUtil.isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Please enter a valid account number.");
        }
        return transactionDAO.findByAccountNumber(accountNumber.trim());
    }

    public List<Transaction> getUserTransactions(int userId) throws SQLException {
        return transactionDAO.findByUserId(userId);
    }
}
