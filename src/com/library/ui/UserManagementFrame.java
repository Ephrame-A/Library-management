package com.library.ui;

import com.library.dao.UserDAO;
import com.library.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static com.library.ui.UiTheme.*;

public class UserManagementFrame extends JFrame {

    private UserDAO userDAO;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private User currentUser;

    private JPanel statsPanel;

    public UserManagementFrame(User currentUser) {
        this.currentUser = currentUser;
        UiTheme.applyDefaults();
        userDAO = new UserDAO();
        initComponents();
        loadUsers();
        refreshStats();
    }

    private void refreshStats() {
        statsPanel.removeAll();
        int librarians = userDAO.getUserCountByRole("LIBRARIAN");
        int members = userDAO.getUserCountByRole("MEMBER");
        int total = librarians + members + userDAO.getUserCountByRole("ADMIN");

        statsPanel.add(createStatCard("Total Users", String.valueOf(total), ACCENT));
        statsPanel.add(createStatCard("Librarians", String.valueOf(librarians), Color.ORANGE));
        statsPanel.add(createStatCard("Members", String.valueOf(members), Color.CYAN));
        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private void initComponents() {
        setTitle("User Management");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        primeFrame(this);

        add(new UiTheme.GradientHeader("People & Access", "Global User Registry"), BorderLayout.NORTH);

        // Sidebar / Action Panel
        JPanel actionToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        actionToolbar.setBackground(CARD);
        actionToolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 55, 75)));
        
        JButton btnAddUser = new JButton("Add New User");
        JButton btnDeleteUser = new JButton("Remove Selected");
        JButton btnRefresh = new JButton("Sync Data");

        stylePrimaryButton(btnAddUser);
        styleDangerButton(btnDeleteUser);
        styleGhostButton(btnRefresh);

        btnAddUser.addActionListener(e -> openAddUserDialog());
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());
        btnRefresh.addActionListener(e -> loadUsers());

        actionToolbar.add(btnAddUser);
        actionToolbar.add(btnDeleteUser);
        actionToolbar.add(btnRefresh);

        // Stats Panel
        statsPanel = new JPanel(new GridLayout(1, 4, 20, 0)); // Extra slot for spacing
        statsPanel.setBackground(BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Table
        String[] columnNames = {"ID", "Full Name", "Email Address", "Access Level"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        userTable = new JTable(tableModel);
        styleTable(userTable);
        
        JScrollPane scroll = new JScrollPane(userTable);
        scroll.getViewport().setBackground(BG);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setBackground(BG);
        mainWrapper.add(actionToolbar, BorderLayout.NORTH);
        
        JPanel tableContent = new JPanel(new BorderLayout());
        tableContent.setBackground(BG);
        tableContent.add(statsPanel, BorderLayout.NORTH);
        tableContent.add(scroll, BorderLayout.CENTER);
        
        mainWrapper.add(tableContent, BorderLayout.CENTER);
        add(mainWrapper, BorderLayout.CENTER);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User u : users) {
            tableModel.addRow(new Object[]{
                u.getId(), u.getName(), u.getEmail(), u.getRole()
            });
        }
        refreshStats();
    }

    private void openAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add New User", true);
        dialog.setSize(400, 600); // Increased height to prevent clipping
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);
        primeFrame(new JFrame()); // Just to set colors, but we'll do it manually for dialog

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD);
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridx = 0;

        JTextField txtName = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        
        String[] roles;
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            roles = new String[]{"MEMBER", "LIBRARIAN"};
        } else {
            roles = new String[]{"MEMBER"};
        }
        JComboBox<String> cmbRole = new JComboBox<>(roles);

        gbc.gridy = 0; content.add(new JLabel("Full Name"), gbc);
        gbc.gridy = 1; content.add(txtName, gbc);
        gbc.gridy = 2; content.add(new JLabel("Email Address"), gbc);
        gbc.gridy = 3; content.add(txtEmail, gbc);
        gbc.gridy = 4; content.add(new JLabel("Password"), gbc);
        gbc.gridy = 5; content.add(txtPass, gbc);
        gbc.gridy = 6; content.add(new JLabel("Role"), gbc);
        gbc.gridy = 7; content.add(cmbRole, gbc);

        JButton btnSave = new JButton("Create User");
        stylePrimaryButton(btnSave);
        btnSave.addActionListener(e -> {
            String name = txtName.getText();
            String email = txtEmail.getText();
            String pass = new String(txtPass.getPassword());
            String role = (String) cmbRole.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.");
                return;
            }

            if (userDAO.register(name, email, pass, role)) {
                JOptionPane.showMessageDialog(dialog, "User Created Successfully!");
                loadUsers();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error creating user. Email might exist.");
            }
        });

        gbc.gridy = 8; gbc.insets = new Insets(20, 8, 8, 8);
        content.add(btnSave, gbc);

        dialog.add(new GradientHeader("New Account", "Add a member or librarian"), BorderLayout.NORTH);
        dialog.add(content, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row != -1) {
            int userId = (int) tableModel.getValueAt(row, 0);
            
            if (userId == currentUser.getId()) {
                JOptionPane.showMessageDialog(this, "You cannot delete your own account while logged in.", "Action Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this user? This will also delete their transaction history.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (userDAO.deleteUser(userId)) {
                    loadUsers();
                    JOptionPane.showMessageDialog(this, "User Deleted.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error deleting user.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user.");
        }
    }
}
