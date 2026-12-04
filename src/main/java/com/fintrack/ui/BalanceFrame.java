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
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Module 8: Balance Enquiry screen fetching live balance and account details from MySQL.
 */
public class BalanceFrame extends JFrame {

    private final User currentUser;
    private final BankingService bankingService;
    private final JComboBox<Account> accountSelector;

    private final JLabel holderValueLabel = new JLabel("--");
    private final JLabel accountNumberValueLabel = new JLabel("--");
    private final JLabel accountTypeValueLabel = new JLabel("--");
    private final JLabel balanceValueLabel = new JLabel("--");
    private final JLabel createdDateValueLabel = new JLabel("--");

    public BalanceFrame(User currentUser, Account activeAccount) {
        this.currentUser = currentUser;
        this.bankingService = new BankingService();
        this.accountSelector = new JComboBox<>();
        UITheme.styleComboBox(accountSelector);

        initUI();
        loadAccounts(activeAccount);
    }

    private void initUI() {
        setTitle("FinTrack - Balance Enquiry");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 470);
        setMinimumSize(new Dimension(470, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("Balance Enquiry");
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
        card.add(UITheme.createFieldLabel("Select Your Account"), gbc);

        gbc.gridy = 1;
        accountSelector.addActionListener(e -> fetchLatestBalance());
        card.add(accountSelector, gbc);

        JPanel detailsPanel = new JPanel(new GridLayout(5, 2, 12, 12));
        detailsPanel.setBackground(UITheme.LIGHT_BLUE_BG);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.LIGHT_BLUE_ACCENT, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        addDetailRow(detailsPanel, "Account Holder:", holderValueLabel);
        addDetailRow(detailsPanel, "Account Number:", accountNumberValueLabel);
        addDetailRow(detailsPanel, "Account Type:", accountTypeValueLabel);
        addDetailRow(detailsPanel, "Current Balance:", balanceValueLabel);
        addDetailRow(detailsPanel, "Opened Date:", createdDateValueLabel);

        balanceValueLabel.setFont(UITheme.FONT_CARD_VALUE);
        balanceValueLabel.setForeground(UITheme.SUCCESS_GREEN);

        gbc.gridy = 2;
        gbc.insets = new Insets(14, 6, 14, 6);
        card.add(detailsPanel, gbc);

        JPanel actions = new JPanel();
        actions.setBackground(UITheme.WHITE);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));

        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());

        JButton refreshBtn = UITheme.createPrimaryButton("Refresh Balance");
        refreshBtn.addActionListener(e -> fetchLatestBalance());

        actions.add(closeBtn);
        actions.add(Box.createHorizontalGlue());
        actions.add(refreshBtn);

        gbc.gridy = 3;
        gbc.insets = new Insets(6, 6, 6, 6);
        card.add(actions, gbc);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.PAGE_BG);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        centerWrap.add(card, BorderLayout.CENTER);
        root.add(centerWrap, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addDetailRow(JPanel panel, String label, JLabel valueLabel) {
        JLabel keyLabel = new JLabel(label);
        keyLabel.setFont(UITheme.FONT_BODY_BOLD);
        keyLabel.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_BODY_BOLD);
        valueLabel.setForeground(UITheme.NAVY_DARK);

        panel.add(keyLabel);
        panel.add(valueLabel);
    }

    private void loadAccounts(Account activeAccount) {
        try {
            List<Account> accounts = bankingService.getUserAccounts(currentUser.getUserId());
            accountSelector.removeAllItems();
            for (Account acc : accounts) {
                accountSelector.addItem(acc);
            }
            if (activeAccount != null) {
                for (int i = 0; i < accountSelector.getItemCount(); i++) {
                    if (accountSelector.getItemAt(i).getAccountNumber().equals(activeAccount.getAccountNumber())) {
                        accountSelector.setSelectedIndex(i);
                        break;
                    }
                }
            }
            fetchLatestBalance();
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Unable to load accounts.\nDetails: " + ex.getMessage());
        }
    }

    private void fetchLatestBalance() {
        Account selected = (Account) accountSelector.getSelectedItem();
        if (selected == null) {
            holderValueLabel.setText(currentUser.getFullName());
            accountNumberValueLabel.setText("No account created yet");
            accountTypeValueLabel.setText("--");
            balanceValueLabel.setText("--");
            createdDateValueLabel.setText("--");
            return;
        }

        try {
            Account fresh = bankingService.getAccountDetails(selected.getAccountNumber());
            holderValueLabel.setText(fresh.getAccountHolderName());
            accountNumberValueLabel.setText(fresh.getAccountNumber());
            accountTypeValueLabel.setText(fresh.getAccountType());
            balanceValueLabel.setText(ValidationUtil.formatCurrency(fresh.getBalance()));
            if (fresh.getCreatedDate() != null) {
                createdDateValueLabel.setText(new SimpleDateFormat("dd MMM yyyy, HH:mm").format(fresh.getCreatedDate()));
            } else {
                createdDateValueLabel.setText("--");
            }
        } catch (IllegalArgumentException ex) {
            UITheme.showError(this, "Account Error", ex.getMessage());
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Failed to fetch latest balance.\nDetails: " + ex.getMessage());
        }
    }
}
