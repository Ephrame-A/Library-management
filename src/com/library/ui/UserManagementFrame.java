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

    public UserManagementFrame(User currentUser) {
        this.currentUser = currentUser;
        UiTheme.applyDefaults();
        userDAO = new UserDAO();
        initComponents();
        loadUsers();
    }

    private void initComponents() {
        setTitle("User Management");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        primeFrame(this);

        add(new UiTheme.GradientHeader("People & Access", "Create and manage library accounts"), BorderLayout.NORTH);

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        statsPanel.add(createStatCard("Total Users", "128", ACCENT));
        statsPanel.add(createStatCard("Librarians", "5", Color.ORANGE));
        statsPanel.add(createStatCard("Members", "122", Color.CYAN));

        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255,255,255,10)));
        
        JButton btnAddUser = new JButton("Add New User");
        JButton btnDeleteUser = new JButton("Delete Selected User");
        JButton btnRefresh = new JButton("Refresh List");

        stylePrimaryButton(btnAddUser);
        styleDangerButton(btnDeleteUser);
        styleGhostButton(btnRefresh);

        btnAddUser.addActionListener(e -> openAddUserDialog());
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());
        btnRefresh.addActionListener(e -> loadUsers());

        topPanel.add(btnAddUser);
        topPanel.add(btnDeleteUser);
        topPanel.add(btnRefresh);

        // Table
        String[] columnNames = {"ID", "Name", "Email", "Role"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        styleTable(userTable);
        JScrollPane scroll = new JScrollPane(userTable);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BG);
        mainContent.add(topPanel, BorderLayout.NORTH);
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(BG);
        centerWrapper.add(statsPanel, BorderLayout.NORTH);
        centerWrapper.add(scroll, BorderLayout.CENTER);
        
        mainContent.add(centerWrapper, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User u : users) {
            tableModel.addRow(new Object[]{
                u.getId(), u.getName(), u.getEmail(), u.getRole()
            });
        }
    }

    private void openAddUserDialog() {
        // Reuse the RegisterFrame logic but slightly modified or just open it
        // Since RegisterFrame disposes itself and opens LoginFrame, we might need to adjust it
        // or create a dedicated AddUserDialog. Let's create a simple dialog here to avoid modifying RegisterFrame too much
        // actually, modifying RegisterFrame to be reusable is better design.
        // For now, let's create a quick dialog to keep it simple and isolated.
        
        JDialog dialog = new JDialog(this, "Add New User", true);
        dialog.setSize(350, 300);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        
        String[] roles;
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            roles = new String[]{"MEMBER", "LIBRARIAN"};
        } else {
            roles = new String[]{"MEMBER"};
        }
        JComboBox<String> cmbRole = new JComboBox<>(roles);

        dialog.add(new JLabel("  Name:")); dialog.add(txtName);
        dialog.add(new JLabel("  Email:")); dialog.add(txtEmail);
        dialog.add(new JLabel("  Password:")); dialog.add(txtPass);
        dialog.add(new JLabel("  Role:")); dialog.add(cmbRole);

        JButton btnSave = new JButton("Create User");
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

        dialog.add(new JLabel(""));
        dialog.add(btnSave);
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
