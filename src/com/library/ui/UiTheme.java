package com.library.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

public final class UiTheme {

    private UiTheme() {}

    public static final Color BG = new Color(15, 15, 20);
    public static final Color CARD = new Color(25, 27, 35);
    public static final Color ACCENT = new Color(100, 108, 255);
    public static final Color ACCENT_HOVER = new Color(120, 128, 255);
    public static final Color ACCENT_SOFT = new Color(150, 160, 255);
    public static final Color TEXT = new Color(245, 247, 250);
    public static final Color MUTED = new Color(140, 150, 170);
    public static final Color DANGER = new Color(255, 82, 82);
    public static final Font UI_FONT = new Font("Inter", Font.PLAIN, 14);
    public static final Font HEADING_FONT = new Font("Inter", Font.BOLD, 22);

    public static void primeFrame(javax.swing.JFrame frame) {
        frame.getContentPane().setBackground(BG);
        frame.setFont(UI_FONT);
        // Set a modern look and feel if possible
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fallback to default
        }
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(UI_FONT.deriveFont(Font.BOLD));
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1, true),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void styleGhostButton(JButton btn) {
        btn.setFont(UI_FONT);
        btn.setBackground(BG);
        btn.setForeground(ACCENT_SOFT);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_SOFT, 1, true),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void styleDangerButton(JButton btn) {
        btn.setFont(UI_FONT);
        btn.setBackground(BG);
        btn.setForeground(DANGER);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER, 1, true),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void styleTable(JTable table) {
        table.setFont(UI_FONT);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(45, 50, 70));
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG);
        header.setForeground(MUTED);
        header.setFont(UI_FONT.deriveFont(Font.BOLD, 12f));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 65, 80)));
    }

    public static JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 10), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(TEXT_DIM);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(accentColor);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(5));
        card.add(lblValue);

        return card;
    }

    public static void applyDefaults() {
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", BG);
        UIManager.put("TextField.background", Color.WHITE);
    }

    public static class GradientHeader extends JComponent {
        private final String title;
        private final String subtitle;

        public GradientHeader(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
            setPreferredSize(new Dimension(100, 70));
            setBorder(new EmptyBorder(14, 18, 14, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT_SOFT);
            g2d.setPaint(gp);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2d.setColor(Color.WHITE);
            g2d.setFont(HEADING_FONT);
            g2d.drawString(title, 16, 28);
            g2d.setFont(UI_FONT);
            g2d.drawString(subtitle, 16, 48);
        }
    }
}
