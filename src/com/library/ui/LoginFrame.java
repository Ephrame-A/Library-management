package com.library.ui;

import com.library.dao.UserDAO;
import com.library.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.library.ui.UiTheme.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        UiTheme.applyDefaults();
        initComponents();
    }

    private void initComponents() {
        setTitle("Library Management System - Login");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        primeFrame(this);

        add(new UiTheme.GradientHeader("Welcome Back", "Login to access your library account"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.gridx = 0;

        // Email
        gbc.gridy = 0; formPanel.add(new JLabel("Email Address"), gbc);
        gbc.gridy = 1; emailField = new JTextField(20); formPanel.add(emailField, gbc);

        // Password
        gbc.gridy = 2; formPanel.add(new JLabel("Password"), gbc);
        gbc.gridy = 3; passwordField = new JPasswordField(20); formPanel.add(passwordField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(CARD);
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        stylePrimaryButton(loginButton);
        styleGhostButton(registerButton);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> {
            this.dispose();
            new RegisterFrame().setVisible(true);
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        gbc.gridy = 4; gbc.insets = new Insets(40, 12, 12, 12);
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Authenticate user
        User user = userDAO.authenticate(email, password);

        if (user != null) {
            // Close login window
            this.dispose();
            // Polymorphism in action: Open the correct dashboard based on user type
            user.showDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
