package com.library.ui;

import com.library.dao.UserDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
        initComponents();
    }

    private void initComponents() {
        setTitle("Library System - Register");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 1, 10, 10));

        JLabel headerLabel = new JLabel("Create New Account", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(headerLabel);

        // Name
        JPanel namePanel = new JPanel(new FlowLayout());
        namePanel.add(new JLabel("Full Name: "));
        nameField = new JTextField(20);
        namePanel.add(nameField);
        add(namePanel);

        // Email
        JPanel emailPanel = new JPanel(new FlowLayout());
        emailPanel.add(new JLabel("Email:     "));
        emailField = new JTextField(20);
        emailPanel.add(emailField);
        add(emailPanel);

        // Password
        JPanel passPanel = new JPanel(new FlowLayout());
        passPanel.add(new JLabel("Password:  "));
        passwordField = new JPasswordField(20);
        passPanel.add(passwordField);
        add(passPanel);

        // Role
        JPanel rolePanel = new JPanel(new FlowLayout());
        rolePanel.add(new JLabel("Role:      "));
        roleComboBox = new JComboBox<>(new String[]{"MEMBER", "LIBRARIAN"});
        rolePanel.add(roleComboBox);
        add(rolePanel);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        backButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        add(buttonPanel);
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
