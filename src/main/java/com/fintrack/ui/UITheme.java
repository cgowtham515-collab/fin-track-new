package com.fintrack.ui;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Shared visual theme, color palette, typography, and Swing component factories
 * for a cohesive navy, white, and light-blue banking UI.
 */
public final class UITheme {

    public static final Color NAVY_DARK = new Color(15, 39, 68);
    public static final Color NAVY_MEDIUM = new Color(24, 58, 98);
    public static final Color PRIMARY_BLUE = new Color(29, 78, 216);
    public static final Color PRIMARY_BLUE_HOVER = new Color(37, 99, 235);
    public static final Color LIGHT_BLUE_BG = new Color(239, 246, 255);
    public static final Color LIGHT_BLUE_ACCENT = new Color(219, 234, 254);
    public static final Color WHITE = Color.WHITE;
    public static final Color PAGE_BG = new Color(244, 247, 252);
    public static final Color BORDER_COLOR = new Color(203, 213, 225);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(71, 85, 105);
    public static final Color SUCCESS_GREEN = new Color(21, 128, 61);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color DANGER_RED = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 226, 226);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_CARD_VALUE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);

    private UITheme() {
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleInputField(field);
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInputField(field);
        return field;
    }

    public static void styleInputField(JComponent field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(WHITE);
        field.setPreferredSize(new Dimension(260, 38));
        field.setBorder(createInputBorder());
    }

    public static <T> void styleComboBox(JComboBox<T> comboBox) {
        comboBox.setFont(FONT_BODY);
        comboBox.setForeground(TEXT_DARK);
        comboBox.setBackground(WHITE);
        comboBox.setPreferredSize(new Dimension(260, 38));
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, LIGHT_BLUE_BG, LIGHT_BLUE_ACCENT, NAVY_DARK);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER_RED, new Color(153, 27, 27), WHITE);
    }

    public static JButton createSidebarButton(String text, String glyph) {
        JButton btn = new JButton("  " + glyph + "   " + text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(NAVY_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(NAVY_MEDIUM);
                btn.setForeground(WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(NAVY_DARK);
                btn.setForeground(new Color(226, 232, 240));
            }
        });
        return btn;
    }

    private static JButton createStyledButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
        return button;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL_BOLD);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(WHITE);
        card.setBorder(createCardBorder());
        return card;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(LIGHT_BLUE_ACCENT);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(NAVY_DARK);
        header.setForeground(WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Draws a crisp banking shield/pillar emblem icon without external image dependencies.
     */
    public static Icon createBankLogoIcon(final int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(PRIMARY_BLUE);
                g2.fillRoundRect(x, y, size, size, size / 4, size / 4);

                g2.setColor(WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.5f, size / 16f)));

                int pad = size / 5;
                int roofY = y + pad + size / 6;
                int[] px = {x + size / 2, x + pad, x + size - pad};
                int[] py = {y + pad, roofY, roofY};
                g2.drawPolygon(px, py, 3);

                int baseTop = y + size - pad - size / 8;
                g2.drawLine(x + pad, baseTop, x + size - pad, baseTop);

                int pillarTop = roofY + 3;
                int pillarBottom = baseTop - 2;
                int col1 = x + pad + size / 8;
                int col2 = x + size / 2;
                int col3 = x + size - pad - size / 8;
                g2.drawLine(col1, pillarTop, col1, pillarBottom);
                g2.drawLine(col2, pillarTop, col2, pillarBottom);
                g2.drawLine(col3, pillarTop, col3, pillarBottom);

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
