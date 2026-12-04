package com.fintrack.ui;

import com.fintrack.model.Account;
import com.fintrack.model.User;
import com.fintrack.service.BankingService;
import com.fintrack.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Module 4: Bank Account Creation screen supporting Savings and Current accounts.
 */
public class CreateAccountFrame extends JFrame {

    private final User currentUser;
    private final BankingService bankingService;
    private final Runnable onSuccessCallback;

    private final JComboBox<String> accountTypeBox;
    private final JTextField initialDepositField;

    public CreateAccountFrame(User currentUser, Runnable onSuccessCallback) {
        this.currentUser = currentUser;
        this.bankingService = new BankingService();
        this.onSuccessCallback = onSuccessCallback;

        this.accountTypeBox = new JComboBox<>(new String[]{Account.TYPE_SAVINGS, Account.TYPE_CURRENT});
        UITheme.styleComboBox(accountTypeBox);
        this.initialDepositField = UITheme.createTextField();
        this.initialDepositField.setText("0.00");

        initUI();
    }

    private void initUI() {
        setTitle("FinTrack - Create Bank Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 410);
        setMinimumSize(new Dimension(440, 380));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("Open a New Bank Account");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.WHITE);
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        card.add(UITheme.createFieldLabel("Account Holder"), gbc);
        gbc.gridy = 1;
        JLabel holderVal = new JLabel(currentUser.getFullName() + " (@" + currentUser.getUsername() + ")");
        holderVal.setFont(UITheme.FONT_BODY_BOLD);
        holderVal.setForeground(UITheme.NAVY_DARK);
        card.add(holderVal, gbc);

        gbc.gridy = 2;
        card.add(UITheme.createFieldLabel("Account Type"), gbc);
        gbc.gridy = 3;
        card.add(accountTypeBox, gbc);

        gbc.gridy = 4;
        card.add(UITheme.createFieldLabel("Initial Deposit Amount (Optional, >= 0.00)"), gbc);
        gbc.gridy = 5;
        card.add(initialDepositField, gbc);

        JLabel infoNote = new JLabel("A unique FinTrack account number will be automatically generated.");
        infoNote.setFont(UITheme.FONT_SMALL);
        infoNote.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 6;
        card.add(infoNote, gbc);

        JPanel actions = new JPanel();
        actions.setBackground(UITheme.WHITE);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton createBtn = UITheme.createPrimaryButton("Create Account");
        createBtn.addActionListener(e -> handleCreateAccount());

        actions.add(cancelBtn);
        actions.add(Box.createHorizontalGlue());
        actions.add(createBtn);

        gbc.gridy = 7;
        card.add(actions, gbc);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.PAGE_BG);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        centerWrap.add(card, BorderLayout.CENTER);
        root.add(centerWrap, BorderLayout.CENTER);

        getRootPane().setDefaultButton(createBtn);
        setContentPane(root);
    }

    private void handleCreateAccount() {
        String accountType = (String) accountTypeBox.getSelectedItem();
        try {
            BigDecimal initialDeposit = ValidationUtil.parseNonNegativeAmount(initialDepositField.getText());
            Account created = bankingService.createAccount(currentUser.getUserId(), accountType, initialDeposit);
            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
            UITheme.showSuccess(
                    this,
                    "Account Created",
                    "Your new " + created.getAccountType() + " account has been created!\n\n"
                            + "Account Number: " + created.getAccountNumber() + "\n"
                            + "Opening Balance: " + ValidationUtil.formatCurrency(created.getBalance())
            );
            dispose();
        } catch (IllegalArgumentException ex) {
            UITheme.showError(this, "Validation Error", ex.getMessage());
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Failed to create account.\nDetails: " + ex.getMessage());
        }
    }
}
