package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import javax.swing.table.JTableHeader;

/** Shared colors and styling for BullRun's Swing screens. */
public final class UITheme {
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(28, 35, 45);
    public static final Color MUTED = new Color(103, 113, 126);
    public static final Color ACCENT = new Color(0, 113, 227);
    public static final Color GAIN = new Color(24, 125, 75);
    public static final Color LOSS = new Color(190, 45, 55);
    public static final Color BORDER = new Color(225, 229, 235);

    private UITheme() { }

    public static void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(ACCENT);
        field.setBorder(fieldBorder(BORDER));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(ACCENT));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER));
            }
        });
        field.setPreferredSize(new java.awt.Dimension(180, 40));

    }

    private static javax.swing.border.Border fieldBorder(Color color) {
        return javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(color),
                javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static JPanel fieldGroup(String labelText, JTextField field) {
        styleField(field);
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 68));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(MUTED);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }
    public static void styleTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setSelectionBackground(new Color(222, 237, 255));
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setForeground(MUTED);
        header.setBackground(new Color(249, 250, 252));
        header.setReorderingAllowed(false);
    }

    public static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(true);
        button.setOpaque(true);
        final Color normal = primary ? ACCENT : SURFACE;
        final Color hover = primary ? new Color(0, 96, 195) : new Color(240, 244, 249);
        button.setBackground(normal);
        button.getModel().addChangeListener(e -> button.setBackground(
                button.getModel().isRollover() ? hover : normal));
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(primary ? ACCENT : BORDER),
                javax.swing.BorderFactory.createEmptyBorder(9, 16, 9, 16)));
    }

    public static JPanel surface() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(BORDER),
                javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }
}