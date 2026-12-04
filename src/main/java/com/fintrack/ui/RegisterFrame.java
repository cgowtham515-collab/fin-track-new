package com.fintrack.ui;

import com.fintrack.model.User;
import com.fintrack.service.AuthenticationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/**
 * Module 1: User Registration screen.
 */
public class RegisterFrame extends JFrame {

    private final JFrame loginFrame;
    private final AuthenticationService authService;

    private final JTextField fullNameField = UITheme.createTextField();
    private final JTextField emailField = UITheme.createTextField();
    private final JTextField phoneField = UITheme.createTextField();
    private final JTextField usernameField = UITheme.createTextField();
    private final JPasswordField passwordField = UITheme.createPasswordField();
    private final JPasswordField confirmPasswordField = UITheme.createPasswordField();

    public RegisterFrame(JFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.authService = new AuthenticationService();
        initUI();
    }

    private void initUI() {
        setTitle("FinTrack - New Customer Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(540, 620);
        setMinimumSize(new Dimension(480, 560));
        setLocationRelativeTo(loginFrame);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (loginFrame != null && !loginFrame.isVisible()) {
                    loginFrame.setVisible(true);
                }
            }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("Create Your FinTrack Profile", UITheme.createBankLogoIcon(30), JLabel.LEFT);
        title.setIconTextGap(12);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.WHITE);
        header.add(title, BorderLayout.CENTER);
        wrapper.add(header, BorderLayout.NORTH);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addField(card, gbc, row++, "Full Name", fullNameField);
        addField(card, gbc, row++, "Email Address", emailField);
        addField(card, gbc, row++, "Phone Number (10-15 digits)", phoneField);
        addField(card, gbc, row++, "Username (4-30 chars, letters/numbers/_)", usernameField);
        addField(card, gbc, row++, "Password (minimum 6 characters)", passwordField);
        addField(card, gbc, row++, "Confirm Password", confirmPasswordField);

        JPanel buttons = new JPanel();
        buttons.setBackground(UITheme.WHITE);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JButton backBtn = UITheme.createSecondaryButton("Back to Login");
        backBtn.addActionListener(e -> returnToLogin());

        JButton registerBtn = UITheme.createPrimaryButton("Register");
        registerBtn.addActionListener(e -> handleRegister());

        buttons.add(backBtn);
        buttons.add(Box.createHorizontalGlue());
        buttons.add(registerBtn);

        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.gridwidth = 1;
        card.add(buttons, gbc);

        JPanel outerPadding = new JPanel(new BorderLayout());
        outerPadding.setBackground(UITheme.PAGE_BG);
        outerPadding.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        outerPadding.add(card, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(outerPadding);
        scrollPane.setBorder(null);
        wrapper.add(scrollPane, BorderLayout.CENTER);

        getRootPane().setDefaultButton(registerBtn);
        setContentPane(wrapper);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int rowIndex, String labelText, javax.swing.JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = rowIndex * 2;
        panel.add(UITheme.createFieldLabel(labelText), gbc);

        gbc.gridy = rowIndex * 2 + 1;
        panel.add(field, gbc);
    }

    private void handleRegister() {
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            UITheme.showError(this, "Validation Error", "Passwords do not match.");
            return;
        }

        try {
            User created = authService.register(fullName, email, phone, username, password);
            UITheme.showSuccess(
                    this,
                    "Registration Successful",
                    "Welcome, " + created.getFullName() + "!\nYour profile has been created. Please sign in to continue."
            );
            returnToLogin();
        } catch (IllegalArgumentException ex) {
            UITheme.showError(this, "Registration Error", ex.getMessage());
        } catch (SQLException ex) {
            UITheme.showError(
                    this,
                    "Database Error",
                    "Could not complete registration.\nDetails: " + ex.getMessage()
            );
        }
    }

    private void returnToLogin() {
        if (loginFrame != null) {
            loginFrame.setVisible(true);
        }
        dispose();
    }
}
