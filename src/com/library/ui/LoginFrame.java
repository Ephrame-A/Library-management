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
    private JButton backButton;
    private UserDAO userDAO;
    private String targetRole;

    public LoginFrame(String targetRole) {
        this.targetRole = targetRole;
        userDAO = new UserDAO();
        UiTheme.applyDefaults();
        initComponents();
    }

    private void initComponents() {
        String roleDisplay = targetRole.substring(0, 1).toUpperCase() + targetRole.substring(1).toLowerCase();
        setTitle("Login - " + roleDisplay);
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        primeFrame(this);

        add(new UiTheme.GradientHeader(roleDisplay + " Login", "Enter your credentials to continue"), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 10), 1),
            BorderFactory.createEmptyBorder(40, 45, 40, 45)
        ));
        formPanel.setMaximumSize(new Dimension(380, 450));

        // Labels and Fields
        JLabel lblEmail = new JLabel("Email Address");
        lblEmail.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblEmail.setForeground(MUTED);
        
        emailField = new JTextField(20);
        emailField.setMaximumSize(new Dimension(300, 45));
        
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblPass.setForeground(MUTED);
        
        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(300, 45));

        // Buttons
        loginButton = new JButton("Login");
        backButton = new JButton("Back to Role Selection");
        
        stylePrimaryButton(loginButton);
        styleGhostButton(backButton);
        
        loginButton.setMaximumSize(new Dimension(300, 45));
        backButton.setMaximumSize(new Dimension(300, 45));
        
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add to form
        formPanel.add(lblEmail);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(35));
        formPanel.add(loginButton);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(backButton);

        mainPanel.add(formPanel);
        add(mainPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> handleLogin());
        backButton.addActionListener(e -> {
            this.dispose();
            new WelcomeFrame().setVisible(true);
        });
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
            if (!user.getRole().equalsIgnoreCase(targetRole)) {
                JOptionPane.showMessageDialog(this, "Access Denied: You are not a " + targetRole, "Role Mismatch", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Close login window
            this.dispose();
            // Polymorphism in action: Open the correct dashboard based on user type
            user.showDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
