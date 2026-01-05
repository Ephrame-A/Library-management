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

    public static final Color BG = new Color(18, 18, 24);
    public static final Color CARD = new Color(28, 30, 38);
    public static final Color ACCENT = new Color(86, 134, 255);
    public static final Color ACCENT_SOFT = new Color(133, 170, 255);
    public static final Color TEXT = new Color(240, 243, 248);
    public static final Color MUTED = new Color(162, 170, 184);
    public static final Font  UI_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font  HEADING_FONT = UI_FONT.deriveFont(Font.BOLD, 20f);

    public static void primeFrame(javax.swing.JFrame frame) {
        frame.getContentPane().setBackground(BG);
        frame.setFont(UI_FONT);
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(UI_FONT);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
    }

    public static void styleGhostButton(JButton btn) {
        btn.setFont(UI_FONT);
        btn.setBackground(CARD);
        btn.setForeground(TEXT);
        btn.setBorder(BorderFactory.createLineBorder(ACCENT));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
    }

    public static void styleTable(JTable table) {
        table.setFont(UI_FONT);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(24);
        table.setGridColor(new Color(60, 65, 78));
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(35, 40, 52));
        header.setForeground(TEXT);
        header.setFont(UI_FONT.deriveFont(Font.BOLD));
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
