package com.fintrack.dao;

import com.fintrack.config.DatabaseConnection;
import com.fintrack.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for CRUD and transactional balance operations on the accounts table.
 */
public class AccountDAO {

    public boolean existsByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE account_number = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Account save(Connection conn, Account account) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_number, account_type, balance) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, account.getUserId());
            stmt.setString(2, account.getAccountNumber().trim());
            stmt.setString(3, account.getAccountType().trim().toUpperCase());
            stmt.setBigDecimal(4, account.getBalance());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Creating account failed, no rows affected.");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    account.setAccountId(keys.getInt(1));
                }
            }
        }
        return findByAccountNumber(conn, account.getAccountNumber()).orElse(account);
    }

    public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findByAccountNumber(conn, accountNumber);
        }
    }

    public Optional<Account> findByAccountNumber(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT a.account_id, a.user_id, a.account_number, a.account_type, a.balance, a.created_date, u.full_name
                FROM accounts a
                JOIN users u ON a.user_id = u.user_id
                WHERE a.account_number = ?
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Fetches and row-locks an account inside an active database transaction.
     */
    public Optional<Account> findByAccountNumberForUpdate(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT a.account_id, a.user_id, a.account_number, a.account_type, a.balance, a.created_date, u.full_name
                FROM accounts a
                JOIN users u ON a.user_id = u.user_id
                WHERE a.account_number = ?
                FOR UPDATE
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Account> findByUserId(int userId) throws SQLException {
        String sql = """
                SELECT a.account_id, a.user_id, a.account_number, a.account_type, a.balance, a.created_date, u.full_name
                FROM accounts a
                JOIN users u ON a.user_id = u.user_id
                WHERE a.user_id = ?
                ORDER BY a.created_date ASC, a.account_id ASC
                """;
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        }
        return accounts;
    }

    public boolean updateBalance(Connection conn, String accountNumber, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, newBalance);
            stmt.setString(2, accountNumber.trim());
            return stmt.executeUpdate() == 1;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setUserId(rs.getInt("user_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setCreatedDate(rs.getTimestamp("created_date"));
        account.setAccountHolderName(rs.getString("full_name"));
        return account;
    }
}
