package com.fintrack.ui;

import com.fintrack.model.Account;
import com.fintrack.model.User;
import com.fintrack.service.BankingService;
import com.fintrack.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
 * Module 6: Withdraw Money screen.
 */
public class WithdrawFrame extends JFrame {

    private final User currentUser;
    private final BankingService bankingService;
    private final Runnable onSuccessCallback;

    private final JTextField accountNumberField;
    private final JTextField amountField;
    private final JTextField descriptionField;
    private final JLabel balancePreviewLabel;

    public WithdrawFrame(User currentUser, Account activeAccount, Runnable onSuccessCallback) {
        this.currentUser = currentUser;
        this.bankingService = new BankingService();
        this.onSuccessCallback = onSuccessCallback;

        this.accountNumberField = UITheme.createTextField();
        this.amountField = UITheme.createTextField();
        this.descriptionField = UITheme.createTextField();
        this.balancePreviewLabel = new JLabel("Available Balance: --");

        if (activeAccount != null) {
            this.accountNumberField.setText(activeAccount.getAccountNumber());
            this.balancePreviewLabel.setText("Available Balance: " + ValidationUtil.formatCurrency(activeAccount.getBalance()));
        }

        initUI();
    }

    private void initUI() {
        setTitle("FinTrack - Withdraw Money");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 440);
        setMinimumSize(new Dimension(440, 400));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("Withdraw Funds");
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
        card.add(UITheme.createFieldLabel("Account Number"), gbc);
        gbc.gridy = 1;
        card.add(accountNumberField, gbc);

        gbc.gridy = 2;
        balancePreviewLabel.setFont(UITheme.FONT_SMALL_BOLD);
        balancePreviewLabel.setForeground(UITheme.PRIMARY_BLUE);
        card.add(balancePreviewLabel, gbc);

        gbc.gridy = 3;
        card.add(UITheme.createFieldLabel("Withdrawal Amount"), gbc);
        gbc.gridy = 4;
        card.add(amountField, gbc);

        gbc.gridy = 5;
        card.add(UITheme.createFieldLabel("Description (Optional)"), gbc);
        gbc.gridy = 6;
        card.add(descriptionField, gbc);

        JPanel actions = new JPanel();
        actions.setBackground(UITheme.WHITE);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());

        JButton withdrawBtn = UITheme.createPrimaryButton("Confirm Withdrawal");
        withdrawBtn.addActionListener(e -> handleWithdraw());

        actions.add(closeBtn);
        actions.add(Box.createHorizontalGlue());
        actions.add(withdrawBtn);

        gbc.gridy = 7;
        card.add(actions, gbc);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.PAGE_BG);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        centerWrap.add(card, BorderLayout.CENTER);
        root.add(centerWrap, BorderLayout.CENTER);

        getRootPane().setDefaultButton(withdrawBtn);
        setContentPane(root);
    }

    private void handleWithdraw() {
        String accountNumber = accountNumberField.getText();
        try {
            BigDecimal amount = ValidationUtil.parsePositiveAmount(amountField.getText());
            BigDecimal updatedBalance = bankingService.withdraw(
                    currentUser.getUserId(),
                    accountNumber,
                    amount,
                    descriptionField.getText()
            );
            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
            UITheme.showSuccess(
                    this,
                    "Withdrawal Successful",
                    "Withdrew " + ValidationUtil.formatCurrency(amount) + " from account " + accountNumber.trim() + ".\n\n"
                            + "Remaining Balance: " + ValidationUtil.formatCurrency(updatedBalance)
            );
            dispose();
        } catch (IllegalStateException ex) {
            UITheme.showError(this, "Insufficient Balance", ex.getMessage());
        } catch (IllegalArgumentException | SecurityException ex) {
            UITheme.showError(this, "Withdrawal Error", ex.getMessage());
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Withdrawal failed.\nDetails: " + ex.getMessage());
        }
    }
}
