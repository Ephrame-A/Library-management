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

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 10), 1),
            BorderFactory.createEmptyBorder(30, 45, 30, 45)
        ));
        formPanel.setPreferredSize(new Dimension(380, 520));

        // Labels and Fields
        JLabel lblName = new JLabel("Full Name");
        lblName.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblName.setForeground(MUTED);
        nameField = new JTextField(20);
        nameField.setMaximumSize(new Dimension(300, 40));

        JLabel lblEmail = new JLabel("Email Address");
        lblEmail.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblEmail.setForeground(MUTED);
        emailField = new JTextField(20);
        emailField.setMaximumSize(new Dimension(300, 40));

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblPass.setForeground(MUTED);
        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(300, 40));

        JLabel lblRole = new JLabel("Account Type");
        lblRole.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblRole.setForeground(MUTED);
        
        java.util.List<String> roles = new java.util.ArrayList<>();
        roles.add("MEMBER");
        roles.add("LIBRARIAN");
        if (!userDAO.isAdminExists()) {
            roles.add("ADMIN");
        }
        roleComboBox = new JComboBox<>(roles.toArray(new String[0]));
        roleComboBox.setMaximumSize(new Dimension(300, 40));

        // Buttons
        registerButton = new JButton("Create Account");
        backButton = new JButton("Back to Login");
        
        stylePrimaryButton(registerButton);
        styleGhostButton(backButton);
        
        registerButton.setMaximumSize(new Dimension(300, 45));
        backButton.setMaximumSize(new Dimension(300, 45));

        // Alignments
        Component[] components = {lblName, nameField, lblEmail, emailField, lblPass, passwordField, lblRole, roleComboBox, registerButton, backButton};
        for (Component c : components) {
            ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        // Add to form
        formPanel.add(lblName);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(lblEmail);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(lblRole);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(roleComboBox);
        formPanel.add(Box.createVerticalStrut(30));
        formPanel.add(registerButton);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(backButton);

        mainPanel.add(formPanel);
        add(mainPanel, BorderLayout.CENTER);

        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> {
            this.dispose();
            new WelcomeFrame().setVisible(true);
        });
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
            new WelcomeFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
