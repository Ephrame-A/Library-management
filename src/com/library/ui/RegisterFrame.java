package com.library.ui;

import com.library.dao.UserDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.library.ui.UiTheme.*;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backButton;
    private UserDAO userDAO;

    public RegisterFrame() {
        userDAO = new UserDAO();
        UiTheme.applyDefaults();
        initComponents();
    }

    private void initComponents() {
        setTitle("Library System - Register");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        primeFrame(this);

        add(new UiTheme.GradientHeader("Join Us", "Create your library account"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        // Name
        gbc.gridy = 0; formPanel.add(new JLabel("Full Name"), gbc);
        gbc.gridy = 1; nameField = new JTextField(20); formPanel.add(nameField, gbc);

        // Email
        gbc.gridy = 2; formPanel.add(new JLabel("Email Address"), gbc);
        gbc.gridy = 3; emailField = new JTextField(20); formPanel.add(emailField, gbc);

        // Password
        gbc.gridy = 4; formPanel.add(new JLabel("Password"), gbc);
        gbc.gridy = 5; passwordField = new JPasswordField(20); formPanel.add(passwordField, gbc);

        // Role
        gbc.gridy = 6; formPanel.add(new JLabel("Account Type"), gbc);
        java.util.List<String> roles = new java.util.ArrayList<>();
        roles.add("MEMBER");
        roles.add("LIBRARIAN");
        if (!userDAO.isAdminExists()) {
            roles.add("ADMIN");
        }
        roleComboBox = new JComboBox<>(roles.toArray(new String[0]));
        gbc.gridy = 7; formPanel.add(roleComboBox, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(CARD);
        registerButton = new JButton("Create Account");
        backButton = new JButton("Back to Login");

        stylePrimaryButton(registerButton);
        styleGhostButton(backButton);

        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        gbc.gridy = 8; gbc.insets = new Insets(30, 10, 10, 10);
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    private void handleRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.register(name, email, password, role)) {
            JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.");
            this.dispose();
            new LoginFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
