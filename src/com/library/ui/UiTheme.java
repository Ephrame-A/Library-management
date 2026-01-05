package com.library.ui;
import javax.swing.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;

public final class UiTheme {

    private UiTheme() {}

    public static final Color BG = new Color(10, 14, 23);         // Deeper, professional navy
    public static final Color CARD = new Color(22, 28, 45);       // Subtle card contrast
    public static final Color ACCENT = new Color(74, 144, 226);    // Modern Blue
    public static final Color ACCENT_HOVER = new Color(90, 160, 240);
    public static final Color ACCENT_SOFT = new Color(74, 144, 226, 40);
    public static final Color TEXT = Color.WHITE;                 // Pure white for readability
    public static final Color MUTED = new Color(180, 190, 210);   // Slightly dimmed for labels
    public static final Color TEXT_DIM = new Color(160, 170, 190);
    public static final Color DANGER = new Color(255, 107, 107);
    
    public static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font UI_FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBHEADING_FONT = new Font("Segoe UI", Font.PLAIN, 15);

    public static void primeFrame(javax.swing.JFrame frame) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        applyDefaults();
        frame.getContentPane().setBackground(BG);
        frame.setFont(UI_FONT);
    }

    private static void addButtonHoverEffect(JButton btn, Color normalBg, Color hoverBg) {
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hoverBg);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(normalBg);
            }
        });
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setUI(new BasicButtonUI());
        btn.setFont(UI_FONT_BOLD);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        addButtonHoverEffect(btn, ACCENT, ACCENT_HOVER);
    }

    public static void styleGhostButton(JButton btn) {
        btn.setUI(new BasicButtonUI());
        btn.setFont(UI_FONT);
        btn.setBackground(CARD);
        btn.setForeground(TEXT);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createLineBorder(ACCENT, 1));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        addButtonHoverEffect(btn, CARD, new Color(30, 38, 55));
    }

    public static void styleDangerButton(JButton btn) {
        btn.setUI(new BasicButtonUI());
        btn.setFont(UI_FONT);
        btn.setBackground(BG);
        btn.setForeground(DANGER);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createLineBorder(DANGER, 1));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void styleTable(JTable table) {
        table.setFont(UI_FONT);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(40);
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG);
        header.setForeground(MUTED);
        header.setFont(UI_FONT_BOLD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 55, 75)));
    }

    public static JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 15), 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblTitle.setForeground(TEXT_DIM);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(HEADING_FONT);
        lblValue.setForeground(accentColor);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(lblValue);

        return card;
    }

    public static void applyDefaults() {
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", UI_FONT);
        
        // Inputs: White background with black text for high visibility
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", Color.BLACK);
        UIManager.put("TextField.caretColor", Color.BLACK);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", Color.BLACK);
        UIManager.put("PasswordField.caretColor", Color.BLACK);
        UIManager.put("PasswordField.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", Color.BLACK);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BG);
        UIManager.put("Table.selectionBackground", ACCENT_SOFT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", BG);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("ScrollPane.background", BG);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        
        // TabbedPane: Ensure tab text is black for visibility
        UIManager.put("TabbedPane.background", CARD);
        UIManager.put("TabbedPane.foreground", Color.BLACK);
        UIManager.put("TabbedPane.selected", ACCENT);
        UIManager.put("TabbedPane.selectHighlight", ACCENT);
        UIManager.put("TabbedPane.tabAreaBackground", CARD);
        UIManager.put("TabbedPane.unselectedBackground", new Color(30, 38, 55));
        
        // Buttons: Ensure they are visible if they default to white
        UIManager.put("Button.background", Color.WHITE);
        UIManager.put("Button.foreground", Color.BLACK);
        UIManager.put("Button.font", UI_FONT_BOLD);
        UIManager.put("Button.select", new Color(230, 230, 230));
        UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // Transparent focus
    }

    public static class GradientHeader extends JComponent {
        private final String title;
        private final String subtitle;

        public GradientHeader(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
            setPreferredSize(new Dimension(100, 100)); // Slightly taller
            setBorder(new EmptyBorder(25, 30, 25, 30));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            GradientPaint gp = new GradientPaint(0, 0, new Color(30, 42, 70), getWidth(), getHeight(), new Color(15, 20, 35));
            g2d.setPaint(gp);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 0, 0); // No round corners for header
            
            // Bottom border line
            g2d.setColor(new Color(45, 55, 75));
            g2d.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);

            g2d.setColor(Color.WHITE);
            g2d.setFont(HEADING_FONT);
            g2d.drawString(title, 30, 45);
            
            g2d.setColor(MUTED);
            g2d.setFont(SUBHEADING_FONT);
            g2d.drawString(subtitle, 30, 70);
        }
    }
}
