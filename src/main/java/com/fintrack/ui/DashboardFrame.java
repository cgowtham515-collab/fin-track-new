package com.fintrack.ui;

import com.fintrack.model.Account;
import com.fintrack.model.Transaction;
import com.fintrack.model.User;
import com.fintrack.service.BankingService;
import com.fintrack.service.TransactionService;
import com.fintrack.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Module 3: Main Banking Dashboard screen after successful user authentication.
 */
public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final BankingService bankingService;
    private final TransactionService transactionService;

    private final JComboBox<Account> accountSelector;
    private final JLabel accountNumberValueLabel;
    private final JLabel balanceValueLabel;
    private final JLabel accountTypeValueLabel;
    private final DefaultTableModel recentTxModel;

    private boolean suppressAccountChangeEvent = false;

    public DashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        this.bankingService = new BankingService();
        this.transactionService = new TransactionService();

        this.accountSelector = new JComboBox<>();
        UITheme.styleComboBox(accountSelector);
        this.accountSelector.setPreferredSize(new Dimension(250, 36));

        this.accountNumberValueLabel = new JLabel("No Account");
        this.balanceValueLabel = new JLabel("$0.00");
        this.accountTypeValueLabel = new JLabel("--");

        String[] cols = {"ID", "Type", "Amount", "Date & Time", "Sender", "Recipient", "Status"};
        this.recentTxModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        initUI();
        refreshDashboard();
    }

    private void initUI() {
        setTitle("FinTrack - Banking Dashboard | " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(UITheme.PAGE_BG);
        mainContainer.add(buildTopHeader(), BorderLayout.NORTH);
        mainContainer.add(buildMainContent(), BorderLayout.CENTER);

        root.add(mainContainer, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        JLabel brand = new JLabel("  FinTrack", UITheme.createBankLogoIcon(30), SwingConstants.LEFT);
        brand.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        brand.setForeground(UITheme.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 8));

        sidebar.add(brand);

        JButton overviewBtn = UITheme.createSidebarButton("Dashboard", "\u2302");
        overviewBtn.addActionListener(e -> refreshDashboard());

        JButton createAccBtn = UITheme.createSidebarButton("Create Account", "+");
        createAccBtn.addActionListener(e -> openCreateAccount());

        JButton depositBtn = UITheme.createSidebarButton("Deposit Money", "\u2193");
        depositBtn.addActionListener(e -> openDeposit());

        JButton withdrawBtn = UITheme.createSidebarButton("Withdraw Money", "\u2191");
        withdrawBtn.addActionListener(e -> openWithdraw());

        JButton transferBtn = UITheme.createSidebarButton("Fund Transfer", "\u21C4");
        transferBtn.addActionListener(e -> openTransfer());

        JButton balanceBtn = UITheme.createSidebarButton("Balance Enquiry", "$");
        balanceBtn.addActionListener(e -> openBalanceEnquiry());

        JButton historyBtn = UITheme.createSidebarButton("Transaction History", "\u2630");
        historyBtn.addActionListener(e -> openTransactionHistory());

        JButton detailsBtn = UITheme.createSidebarButton("Account Details", "\u2139");
        detailsBtn.addActionListener(e -> showAccountDetailsDialog());

        sidebar.add(overviewBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(createAccBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(depositBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(withdrawBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(transferBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(balanceBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(historyBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(detailsBtn);
        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = UITheme.createDangerButton("Logout");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));

        JPanel welcomeBlock = new JPanel();
        welcomeBlock.setBackground(UITheme.WHITE);
        welcomeBlock.setLayout(new BoxLayout(welcomeBlock, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName());
        welcomeLabel.setFont(UITheme.FONT_TITLE);
        welcomeLabel.setForeground(UITheme.NAVY_DARK);

        JLabel subLabel = new JLabel("Signed in as @" + currentUser.getUsername() + "  |  Manage your accounts & transactions");
        subLabel.setFont(UITheme.FONT_SMALL);
        subLabel.setForeground(UITheme.TEXT_MUTED);

        welcomeBlock.add(welcomeLabel);
        welcomeBlock.add(Box.createVerticalStrut(2));
        welcomeBlock.add(subLabel);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setBackground(UITheme.WHITE);

        JLabel accLbl = new JLabel("Active Account:");
        accLbl.setFont(UITheme.FONT_SMALL_BOLD);
        accLbl.setForeground(UITheme.TEXT_MUTED);

        accountSelector.addActionListener(e -> {
            if (!suppressAccountChangeEvent) {
                updateSelectedAccountCards();
                loadRecentTransactions();
            }
        });

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshDashboard());

        rightControls.add(accLbl);
        rightControls.add(accountSelector);
        rightControls.add(refreshBtn);

        header.add(welcomeBlock, BorderLayout.WEST);
        header.add(rightControls, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(UITheme.PAGE_BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        // Top section: 3 summary cards + quick actions
        JPanel topSection = new JPanel();
        topSection.setBackground(UITheme.PAGE_BG);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel metricsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        metricsGrid.setBackground(UITheme.PAGE_BG);
        metricsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        metricsGrid.add(buildMetricCard("Account Number", accountNumberValueLabel, UITheme.NAVY_DARK));
        metricsGrid.add(buildMetricCard("Current Balance", balanceValueLabel, UITheme.SUCCESS_GREEN));
        metricsGrid.add(buildMetricCard("Account Type", accountTypeValueLabel, UITheme.PRIMARY_BLUE));

        JPanel quickActionCard = UITheme.createCardPanel();
        quickActionCard.setLayout(new BorderLayout(0, 10));
        quickActionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JLabel qaTitle = new JLabel("Quick Banking Operations");
        qaTitle.setFont(UITheme.FONT_SUBTITLE);
        qaTitle.setForeground(UITheme.NAVY_DARK);
        quickActionCard.add(qaTitle, BorderLayout.NORTH);

        JPanel qaButtons = new JPanel(new GridLayout(1, 6, 10, 0));
        qaButtons.setBackground(UITheme.WHITE);

        JButton qaCreate = UITheme.createSecondaryButton("New Account");
        qaCreate.addActionListener(e -> openCreateAccount());

        JButton qaDeposit = UITheme.createPrimaryButton("Deposit");
        qaDeposit.addActionListener(e -> openDeposit());

        JButton qaWithdraw = UITheme.createSecondaryButton("Withdraw");
        qaWithdraw.addActionListener(e -> openWithdraw());

        JButton qaTransfer = UITheme.createPrimaryButton("Transfer");
        qaTransfer.addActionListener(e -> openTransfer());

        JButton qaBalance = UITheme.createSecondaryButton("Balance");
        qaBalance.addActionListener(e -> openBalanceEnquiry());

        JButton qaHistory = UITheme.createSecondaryButton("History");
        qaHistory.addActionListener(e -> openTransactionHistory());

        qaButtons.add(qaCreate);
        qaButtons.add(qaDeposit);
        qaButtons.add(qaWithdraw);
        qaButtons.add(qaTransfer);
        qaButtons.add(qaBalance);
        qaButtons.add(qaHistory);
        quickActionCard.add(qaButtons, BorderLayout.CENTER);

        topSection.add(metricsGrid);
        topSection.add(Box.createVerticalStrut(16));
        topSection.add(quickActionCard);

        // Bottom section: Recent Transactions table
        JPanel recentCard = UITheme.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 10));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setBackground(UITheme.WHITE);
        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(UITheme.FONT_SUBTITLE);
        recentTitle.setForeground(UITheme.NAVY_DARK);

        JButton viewAllBtn = UITheme.createSecondaryButton("View Full History");
        viewAllBtn.addActionListener(e -> openTransactionHistory());

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAllBtn, BorderLayout.EAST);

        JTable recentTable = new JTable(recentTxModel);
        UITheme.styleTable(recentTable);
        JScrollPane tableScroll = new JScrollPane(recentTable);
        tableScroll.getViewport().setBackground(UITheme.WHITE);

        recentCard.add(recentHeader, BorderLayout.NORTH);
        recentCard.add(tableScroll, BorderLayout.CENTER);

        content.add(topSection, BorderLayout.NORTH);
        content.add(recentCard, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildMetricCard(String titleText, JLabel valueLabel, Color accentColor) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(titleText);
        title.setFont(UITheme.FONT_SMALL_BOLD);
        title.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_CARD_VALUE);
        valueLabel.setForeground(accentColor);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        return card;
    }

    public void refreshDashboard() {
        String previouslySelected = getSelectedAccountNumber();
        try {
            List<Account> accounts = bankingService.getUserAccounts(currentUser.getUserId());
            suppressAccountChangeEvent = true;
            accountSelector.removeAllItems();
            for (Account acc : accounts) {
                accountSelector.addItem(acc);
            }
            if (previouslySelected != null) {
                for (int i = 0; i < accountSelector.getItemCount(); i++) {
                    if (accountSelector.getItemAt(i).getAccountNumber().equals(previouslySelected)) {
                        accountSelector.setSelectedIndex(i);
                        break;
                    }
                }
            }
            suppressAccountChangeEvent = false;

            updateSelectedAccountCards();
            loadRecentTransactions();
        } catch (SQLException ex) {
            suppressAccountChangeEvent = false;
            UITheme.showError(this, "Database Error", "Unable to refresh dashboard.\nDetails: " + ex.getMessage());
        }
    }

    private void updateSelectedAccountCards() {
        Account selected = (Account) accountSelector.getSelectedItem();
        if (selected == null) {
            accountNumberValueLabel.setText("No Account Yet");
            balanceValueLabel.setText("$0.00");
            accountTypeValueLabel.setText("Click 'New Account'");
        } else {
            accountNumberValueLabel.setText(selected.getAccountNumber());
            balanceValueLabel.setText(ValidationUtil.formatCurrency(selected.getBalance()));
            accountTypeValueLabel.setText(selected.getAccountType());
        }
    }

    private void loadRecentTransactions() {
        recentTxModel.setRowCount(0);
        Account selected = (Account) accountSelector.getSelectedItem();
        try {
            List<Transaction> txs = selected != null
                    ? transactionService.getAccountTransactions(selected.getAccountNumber())
                    : transactionService.getUserTransactions(currentUser.getUserId());

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
            int limit = Math.min(txs.size(), 10);
            for (int i = 0; i < limit; i++) {
                Transaction tx = txs.get(i);
                recentTxModel.addRow(new Object[]{
                        tx.getTransactionId(),
                        tx.getTransactionType(),
                        ValidationUtil.formatCurrency(tx.getAmount()),
                        tx.getTransactionDate() != null ? sdf.format(tx.getTransactionDate()) : "--",
                        tx.getSenderAccount(),
                        tx.getRecipientAccount(),
                        tx.getStatus()
                });
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Unable to load recent transactions.\nDetails: " + ex.getMessage());
        }
    }

    private Account getSelectedAccount() {
        return (Account) accountSelector.getSelectedItem();
    }

    private String getSelectedAccountNumber() {
        Account acc = getSelectedAccount();
        return acc != null ? acc.getAccountNumber() : null;
    }

    private boolean ensureHasAccount() {
        if (getSelectedAccount() == null) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "You do not have a bank account yet.\nWould you like to create one now?",
                    "No Account Found",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (choice == JOptionPane.YES_OPTION) {
                openCreateAccount();
            }
            return false;
        }
        return true;
    }

    private void openCreateAccount() {
        new CreateAccountFrame(currentUser, this::refreshDashboard).setVisible(true);
    }

    private void openDeposit() {
        new DepositFrame(getSelectedAccount(), this::refreshDashboard).setVisible(true);
    }

    private void openWithdraw() {
        if (ensureHasAccount()) {
            new WithdrawFrame(currentUser, getSelectedAccount(), this::refreshDashboard).setVisible(true);
        }
    }

    private void openTransfer() {
        if (ensureHasAccount()) {
            new TransferFrame(currentUser, getSelectedAccount(), this::refreshDashboard).setVisible(true);
        }
    }

    private void openBalanceEnquiry() {
        new BalanceFrame(currentUser, getSelectedAccount()).setVisible(true);
    }

    private void openTransactionHistory() {
        new TransactionHistoryFrame(currentUser, getSelectedAccount()).setVisible(true);
    }

    private void showAccountDetailsDialog() {
        Account selected = getSelectedAccount();
        if (selected == null) {
            ensureHasAccount();
            return;
        }
        try {
            Account fresh = bankingService.getAccountDetails(selected.getAccountNumber());
            String createdStr = fresh.getCreatedDate() != null
                    ? new SimpleDateFormat("dd MMM yyyy, HH:mm:ss").format(fresh.getCreatedDate())
                    : "--";
            String details = "Customer Name : " + currentUser.getFullName() + "\n"
                    + "Username      : " + currentUser.getUsername() + "\n"
                    + "Email         : " + currentUser.getEmail() + "\n"
                    + "Phone         : " + currentUser.getPhone() + "\n"
                    + "----------------------------------------\n"
                    + "Account Number: " + fresh.getAccountNumber() + "\n"
                    + "Account Type  : " + fresh.getAccountType() + "\n"
                    + "Balance       : " + ValidationUtil.formatCurrency(fresh.getBalance()) + "\n"
                    + "Created Date  : " + createdStr;
            JOptionPane.showMessageDialog(this, details, "Account Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Unable to fetch account details.\nDetails: " + ex.getMessage());
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out of FinTrack?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
