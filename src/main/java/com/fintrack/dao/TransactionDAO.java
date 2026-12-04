package com.fintrack.dao;

import com.fintrack.config.DatabaseConnection;
import com.fintrack.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for recording and retrieving banking transactions.
 */
public class TransactionDAO {

    public Transaction save(Connection conn, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount, description, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, transaction.getAccountNumber().trim());
            stmt.setString(2, transaction.getTransactionType().trim());
            stmt.setBigDecimal(3, transaction.getAmount());
            stmt.setString(4, transaction.getDescription());
            stmt.setString(5, transaction.getStatus().trim());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Recording transaction failed, no rows affected.");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    transaction.setTransactionId(keys.getInt(1));
                }
            }
            return transaction;
        }
    }

    public List<Transaction> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = """
                SELECT transaction_id, account_number, transaction_type, amount, transaction_date, description, status
                FROM transactions
                WHERE account_number = ?
                ORDER BY transaction_date DESC, transaction_id DESC
                """;
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        }
        return transactions;
    }

    public List<Transaction> findByUserId(int userId) throws SQLException {
        String sql = """
                SELECT t.transaction_id, t.account_number, t.transaction_type, t.amount, t.transaction_date, t.description, t.status
                FROM transactions t
                JOIN accounts a ON t.account_number = a.account_number
                WHERE a.user_id = ?
                ORDER BY t.transaction_date DESC, t.transaction_id DESC
                """;
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        }
        return transactions;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setTransactionId(rs.getInt("transaction_id"));
        tx.setAccountNumber(rs.getString("account_number"));
        tx.setTransactionType(rs.getString("transaction_type"));
        tx.setAmount(rs.getBigDecimal("amount"));
        tx.setTransactionDate(rs.getTimestamp("transaction_date"));
        tx.setDescription(rs.getString("description"));
        tx.setStatus(rs.getString("status"));
        return tx;
    }
}
