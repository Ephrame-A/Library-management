package com.library.ui;

import com.library.model.User;
import javax.swing.*;
import java.awt.*;

public class MemberDashboard extends JFrame {
    
    private User user;

    public MemberDashboard(User user) {
        this.user = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("Library System - Member Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Simple welcome message for now
        JLabel welcomeLabel = new JLabel("Welcome, Member: " + user.getName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(welcomeLabel);
    }
}
