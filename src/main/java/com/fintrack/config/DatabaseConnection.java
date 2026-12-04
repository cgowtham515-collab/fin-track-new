package com.fintrack.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to the FinTrack MySQL database.
 * Reads configuration from db.properties on the classpath with environment variable overrides.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/fintrack_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url;
    private static String username;
    private static String password;

    static {
        loadConfiguration();
    }

    private DatabaseConnection() {
    }

    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException ignored) {
            // Fall back to defaults / environment variables if db.properties cannot be read
        }

        url = resolveSetting("FINTRACK_DB_URL", props.getProperty("db.url"), DEFAULT_URL);
        username = resolveSetting("FINTRACK_DB_USER", props.getProperty("db.username"), DEFAULT_USERNAME);
        password = resolveSetting("FINTRACK_DB_PASSWORD", props.getProperty("db.password"), DEFAULT_PASSWORD);
    }

    private static String resolveSetting(String envKey, String propValue, String fallback) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        if (propValue != null) {
            return propValue.trim();
        }
        return fallback;
    }

    /**
     * Opens and returns a fresh JDBC Connection to the configured MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found on classpath. Please ensure mysql-connector-j is included.", ex);
        }
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Verifies whether a database connection can be established.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    public static String getUrl() {
        return url;
    }
}
