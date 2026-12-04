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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Module 9: Transaction History screen displaying full transaction records with filtering and refresh.
 */
public class TransactionHistoryFrame extends JFrame {

    private static final String ALL_ACCOUNTS_OPTION = "All My Accounts";

    private final User currentUser;
    private final BankingService bankingService;
    private final TransactionService transactionService;

    private final JComboBox<String> accountFilterBox;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel countLabel;

    public TransactionHistoryFrame(User currentUser, Account activeAccount) {
        this.currentUser = currentUser;
        this.bankingService = new BankingService();
        this.transactionService = new TransactionService();

        this.accountFilterBox = new JComboBox<>();
        UITheme.styleComboBox(accountFilterBox);
        this.accountFilterBox.setPreferredSize(new Dimension(220, 36));

        String[] columns = {
                "Transaction ID",
                "Type",
                "Amount",
                "Date & Time",
                "Sender Account",
                "Recipient Account",
                "Description",
                "Status"
        };
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(tableModel);
        this.countLabel = new JLabel("0 transactions");

        initUI();
        loadAccountFilterOptions(activeAccount);
        loadTransactions();
    }

    private void initUI() {
        setTitle("FinTrack - Transaction History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 560);
        setMinimumSize(new Dimension(820, 460));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel("Transaction History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel toolbar = new JPanel();
        toolbar.setBackground(UITheme.WHITE);
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.X_AXIS));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel filterLbl = new JLabel("Account Filter:  ");
        filterLbl.setFont(UITheme.FONT_BODY_BOLD);
        filterLbl.setForeground(UITheme.TEXT_DARK);

        accountFilterBox.addActionListener(e -> loadTransactions());

        JButton refreshBtn = UITheme.createPrimaryButton("Refresh Records");
        refreshBtn.addActionListener(e -> loadTransactions());

        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());

        countLabel.setFont(UITheme.FONT_SMALL_BOLD);
        countLabel.setForeground(UITheme.TEXT_MUTED);

        toolbar.add(filterLbl);
        toolbar.add(accountFilterBox);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(countLabel);
        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(refreshBtn);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(closeBtn);

        UITheme.styleTable(table);
        configureTableRenderers();

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UITheme.PAGE_BG);
        centerPanel.add(toolbar, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        scrollPane.getViewport().setBackground(UITheme.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(centerPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void configureTableRenderers() {
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(155);
        table.getColumnModel().getColumn(4).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setPreferredWidth(125);
        table.getColumnModel().getColumn(6).setPreferredWidth(210);
        table.getColumnModel().getColumn(7).setPreferredWidth(85);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String status = value != null ? value.toString() : "";
                if (!isSelected) {
                    if (Transaction.STATUS_SUCCESS.equalsIgnoreCase(status)) {
                        comp.setForeground(UITheme.SUCCESS_GREEN);
                        comp.setBackground(UITheme.SUCCESS_BG);
                    } else {
                        comp.setForeground(UITheme.DANGER_RED);
                        comp.setBackground(UITheme.DANGER_BG);
                    }
                }
                return comp;
            }
        });
    }

    private void loadAccountFilterOptions(Account activeAccount) {
        try {
            accountFilterBox.removeAllItems();
            accountFilterBox.addItem(ALL_ACCOUNTS_OPTION);
            List<Account> accounts = bankingService.getUserAccounts(currentUser.getUserId());
            for (Account acc : accounts) {
                accountFilterBox.addItem(acc.getAccountNumber());
            }
            if (activeAccount != null) {
                accountFilterBox.setSelectedItem(activeAccount.getAccountNumber());
            }
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Unable to load account filter.\nDetails: " + ex.getMessage());
        }
    }

    private void loadTransactions() {
        String selectedFilter = (String) accountFilterBox.getSelectedItem();
        if (selectedFilter == null) {
            return;
        }
        try {
            List<Transaction> records = ALL_ACCOUNTS_OPTION.equals(selectedFilter)
                    ? transactionService.getUserTransactions(currentUser.getUserId())
                    : transactionService.getAccountTransactions(selectedFilter);

            tableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");

            for (Transaction tx : records) {
                String formattedDate = tx.getTransactionDate() != null
                        ? sdf.format(tx.getTransactionDate())
                        : "--";
                tableModel.addRow(new Object[]{
                        tx.getTransactionId(),
                        tx.getTransactionType(),
                        ValidationUtil.formatCurrency(tx.getAmount()),
                        formattedDate,
                        tx.getSenderAccount(),
                        tx.getRecipientAccount(),
                        tx.getDescription() != null ? tx.getDescription() : "",
                        tx.getStatus()
                });
            }
            countLabel.setText(records.size() + (records.size() == 1 ? " transaction" : " transactions"));
        } catch (SQLException ex) {
            UITheme.showError(this, "Database Error", "Failed to load transaction history.\nDetails: " + ex.getMessage());
        }
    }
}
