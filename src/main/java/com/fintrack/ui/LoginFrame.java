package com.fintrack.ui;

import com.fintrack.config.DatabaseConnection;
import com.fintrack.model.User;
import com.fintrack.service.AuthenticationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;

/**
 * Module 2: Login and Authentication screen.
 */
public class LoginFrame extends JFrame {

    private final AuthenticationService authService;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginFrame() {
        this.authService = new AuthenticationService();
        this.usernameField = UITheme.createTextField();
        this.passwordField = UITheme.createPasswordField();
        this.statusLabel = new JLabel(" ");

        initUI();
    }

    private void initUI() {
        setTitle("FinTrack - Banking Operations Simulator | Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 500);
        setMinimumSize(new Dimension(760, 460));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandingPanel());
        root.add(buildLoginFormPanel());

        setContentPane(root);
    }

    private JPanel buildBrandingPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.NAVY_DARK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(48, 36, 48, 36));

        JLabel iconLabel = new JLabel(UITheme.createBankLogoIcon(56));
        iconLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brandTitle = new JLabel("FinTrack");
        brandTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 30));
        brandTitle.setForeground(UITheme.WHITE);
        brandTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brandSub = new JLabel("<html>Modular Banking Operations Simulator</html>");
        brandSub.setFont(UITheme.FONT_SUBTITLE);
        brandSub.setForeground(UITheme.LIGHT_BLUE_ACCENT);
        brandSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel features = new JLabel(
                "<html><br>"
                        + "&#8226; Secure Account Management<br><br>"
                        + "&#8226; Instant Deposits &amp; Withdrawals<br><br>"
                        + "&#8226; Atomic Fund Transfers<br><br>"
                        + "&#8226; Real-Time Balance &amp; Ledger History"
                        + "</html>"
        );
        features.setFont(UITheme.FONT_BODY);
        features.setForeground(new Color(203, 213, 225));
        features.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(iconLabel);
        panel.add(Box.createVerticalStrut(18));
        panel.add(brandTitle);
        panel.add(Box.createVerticalStrut(6));
        panel.add(brandSub);
        panel.add(Box.createVerticalStrut(24));
        panel.add(features);
        panel.add(Box.createVerticalGlue());

        boolean dbUp = DatabaseConnection.testConnection();
        JLabel dbBadge = new JLabel(dbUp ? "Database: MySQL Connected" : "Database: Check MySQL Connection");
        dbBadge.setFont(UITheme.FONT_SMALL_BOLD);
        dbBadge.setForeground(dbUp ? new Color(134, 239, 172) : new Color(252, 165, 165));
        dbBadge.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(dbBadge);

        return panel;
    }

    private JPanel buildLoginFormPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(UITheme.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(44, 42, 40, 42));

        JPanel form = new JPanel();
        form.setBackground(UITheme.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY_DARK);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to access your FinTrack banking dashboard.");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLabel = UITheme.createFieldLabel("Username");
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel passLabel = UITheme.createFieldLabel("Password");
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);

        JCheckBox showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setBackground(UITheme.WHITE);
        showPasswordCheck.setFont(UITheme.FONT_SMALL);
        showPasswordCheck.setForeground(UITheme.TEXT_MUTED);
        showPasswordCheck.setAlignmentX(LEFT_ALIGNMENT);
        char defaultEcho = passwordField.getEchoChar();
        showPasswordCheck.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : defaultEcho)
        );

        statusLabel.setFont(UITheme.FONT_SMALL_BOLD);
        statusLabel.setForeground(UITheme.DANGER_RED);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginBtn = UITheme.createPrimaryButton("Sign In");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        JButton registerBtn = UITheme.createSecondaryButton("New User? Create an Account");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.setAlignmentX(LEFT_ALIGNMENT);
        registerBtn.addActionListener(e -> openRegisterFrame());

        JLabel demoHint = new JLabel("Demo user: aarav / Password@123", SwingConstants.LEFT);
        demoHint.setFont(UITheme.FONT_SMALL);
        demoHint.setForeground(UITheme.TEXT_MUTED);
        demoHint.setAlignmentX(LEFT_ALIGNMENT);

        form.add(heading);
        form.add(Box.createVerticalStrut(6));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(24));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(14));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));
        form.add(showPasswordCheck);
        form.add(Box.createVerticalStrut(10));
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(10));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(12));
        form.add(registerBtn);
        form.add(Box.createVerticalStrut(16));
        form.add(demoHint);

        getRootPane().setDefaultButton(loginBtn);
        container.add(form, BorderLayout.CENTER);
        return container;
    }

    private void handleLogin() {
        statusLabel.setText(" ");
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User authenticatedUser = authService.login(username, password);
            DashboardFrame dashboard = new DashboardFrame(authenticatedUser);
            dashboard.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            statusLabel.setText(ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        } catch (SQLException ex) {
            UITheme.showError(
                    this,
                    "Database Error",
                    "Unable to connect to MySQL database.\nPlease verify MySQL is running and db.properties is configured.\n\nDetails: "
                            + ex.getMessage()
            );
        }
    }

    private void openRegisterFrame() {
        RegisterFrame registerFrame = new RegisterFrame(this);
        registerFrame.setVisible(true);
        setVisible(false);
    }
}
