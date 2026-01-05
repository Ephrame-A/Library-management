package com.library.ui;

import javax.swing.*;
import java.awt.*;
import static com.library.ui.UiTheme.*;

public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        UiTheme.applyDefaults();
        initComponents();
    }

    private void initComponents() {
        setTitle("Library Management System - Welcome");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Header
        add(new UiTheme.GradientHeader("Library System", "Select your role to continue"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG);
        
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 10), 1),
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));

        JLabel lblSelect = new JLabel("Who are you?");
        lblSelect.setFont(HEADING_FONT);
        lblSelect.setForeground(TEXT);
        lblSelect.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnAdmin = new JButton("Administrator");
        JButton btnLibrarian = new JButton("Librarian");
        JButton btnMember = new JButton("Member");
        
        stylePrimaryButton(btnAdmin);
        stylePrimaryButton(btnLibrarian);
        stylePrimaryButton(btnMember);
        
        // Make buttons same size
        Dimension btnSize = new Dimension(250, 50);
        btnAdmin.setMaximumSize(btnSize);
        btnLibrarian.setMaximumSize(btnSize);
        btnMember.setMaximumSize(btnSize);
        
        btnAdmin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLibrarian.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnMember.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnAdmin.addActionListener(e -> openLogin("ADMIN"));
        btnLibrarian.addActionListener(e -> openLogin("LIBRARIAN"));
        btnMember.addActionListener(e -> openLogin("MEMBER"));

        cardPanel.add(lblSelect);
        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(btnAdmin);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(btnLibrarian);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(btnMember);

        centerPanel.add(cardPanel);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void openLogin(String role) {
        this.dispose();
        new LoginFrame(role).setVisible(true);
    }
}
