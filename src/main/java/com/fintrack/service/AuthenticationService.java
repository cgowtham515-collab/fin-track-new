package com.fintrack.service;

import com.fintrack.dao.UserDAO;
import com.fintrack.model.User;
import com.fintrack.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles user registration and login authentication.
 */
public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService() {
        this(new UserDAO());
    }

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new customer after validating inputs and checking for duplicate username/email.
     */
    public User register(String fullName, String email, String phone, String username, String password)
            throws SQLException {
        if (!ValidationUtil.isValidFullName(fullName)) {
            throw new IllegalArgumentException("Full name must be 2 to 100 characters and contain only letters and spaces.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Phone number must contain 10 to 15 digits (optional leading +).");
        }
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 4 to 30 characters using only letters, digits, or underscores.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        String trimmedUsername = username.trim();
        String trimmedEmail = email.trim();

        if (userDAO.existsByUsername(trimmedUsername)) {
            throw new IllegalArgumentException("Username '" + trimmedUsername + "' is already taken. Please choose another.");
        }
        if (userDAO.existsByEmail(trimmedEmail)) {
            throw new IllegalArgumentException("Email '" + trimmedEmail + "' is already registered.");
        }

        String passwordHash = ValidationUtil.hashPassword(password);
        User newUser = new User(
                fullName.trim(),
                trimmedEmail,
                phone.trim(),
                trimmedUsername,
                passwordHash
        );
        return userDAO.save(newUser);
    }

    /**
     * Authenticates a user using username and password against the database.
     */
    public User login(String username, String password) throws SQLException {
        if (ValidationUtil.isBlank(username) || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter both username and password.");
        }

        Optional<User> userOpt = userDAO.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid username or password. Please try again.");
        }

        User user = userOpt.get();
        if (!ValidationUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password. Please try again.");
        }

        return user;
    }
}
