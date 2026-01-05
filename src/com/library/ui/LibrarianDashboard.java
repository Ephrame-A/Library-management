package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;
import com.library.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// Uses UiTheme for a modern Swing look
import static com.library.ui.UiTheme.*;

public class LibrarianDashboard extends JFrame {
    
    private User user;
    private BookDAO bookDAO;
    private com.library.dao.TransactionDAO transactionDAO;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JPanel statsPanel;

    public LibrarianDashboard(User user) {
        this.user = user;
        this.bookDAO = new BookDAO();
        this.transactionDAO = new com.library.dao.TransactionDAO();
        UiTheme.applyDefaults();
        initComponents();
        loadBooks();
    }

    private void refreshStats() {
        if (statsPanel == null) return;
        statsPanel.removeAll();
        int totalBooks = bookDAO.getTotalBookCount();
        int activeLoans = transactionDAO.getTransactionCountByStatus("ISSUED");
        int pendingReturns = transactionDAO.getTransactionCountByStatus("RETURN_PENDING");
        
        statsPanel.add(createStatCard("Total Books", String.valueOf(totalBooks), ACCENT));
        statsPanel.add(createStatCard("Active Loans", String.valueOf(activeLoans), Color.ORANGE));
        statsPanel.add(createStatCard("Pending Returns", String.valueOf(pendingReturns), Color.CYAN));
        statsPanel.add(createStatCard("System Health", "Optimal", Color.GREEN));
        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private void initComponents() {
        String roleLabel = user.getRole().equalsIgnoreCase("ADMIN") ? "Admin Console" : "Librarian Console";
        setTitle(roleLabel + " - " + user.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        primeFrame(this);

        // Header
        add(new UiTheme.GradientHeader(roleLabel, "Global Management Console"), BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        toolbar.setBackground(CARD);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 55, 75)));

        JButton btnAddBook = new JButton("Add New Book");
        JButton btnDeleteBook = new JButton("Delete Book");
        JButton btnManageUsers = new JButton("User Registry");
        JButton btnViewTransactions = new JButton("Transactions");
        JButton btnLogout = new JButton("Sign Out");

        stylePrimaryButton(btnAddBook);
        styleGhostButton(btnDeleteBook);
        styleGhostButton(btnManageUsers);
        styleGhostButton(btnViewTransactions);
        styleDangerButton(btnLogout);
        
        // Allow both Admin and Librarian to access User Management
        // Permissions are handled inside UserManagementFrame
        btnManageUsers.setVisible(true);

        btnAddBook.addActionListener(e -> showAddBookDialog());
        btnDeleteBook.addActionListener(e -> deleteSelectedBook());
        btnManageUsers.addActionListener(e -> new UserManagementFrame(this.user).setVisible(true));
        btnViewTransactions.addActionListener(e -> new TransactionManagementFrame(this.user.getId()).setVisible(true));
        btnLogout.addActionListener(e -> logout());

        toolbar.add(btnAddBook);
        toolbar.add(btnDeleteBook);
        toolbar.add(btnManageUsers);
        toolbar.add(btnViewTransactions);
        toolbar.add(Box.createHorizontalStrut(50));
        toolbar.add(btnLogout);

        // Stats Panel
        statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        refreshStats();

        // Table
        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Qty", "Price ($)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);

        JScrollPane scroll = new JScrollPane(bookTable);
        scroll.getViewport().setBackground(BG);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG);
        contentArea.add(statsPanel, BorderLayout.NORTH);
        contentArea.add(scroll, BorderLayout.CENTER);
        
        add(toolbar, BorderLayout.SOUTH); // Action bar at the bottom for easy access? No, let's keep it top-ish
        // Actually, let's restructure the main container
        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.add(toolbar, BorderLayout.NORTH);
        mainWrapper.add(contentArea, BorderLayout.CENTER);
        
        add(mainWrapper, BorderLayout.CENTER);
    }

    private void loadBooks() {
        tableModel.setRowCount(0); // Clear existing data
        List<Book> books = bookDAO.getAllBooks();
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity(), b.getPrice()
            });
        }
        refreshStats();
    }

    private void showAddBookDialog() {
        JDialog dialog = new JDialog(this, "Add New Book", true);
        dialog.setSize(350, 350);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField txtIsbn = new JTextField();
        JTextField txtTitle = new JTextField();
        JTextField txtAuthor = new JTextField();
        JTextField txtCategory = new JTextField();
        JTextField txtQty = new JTextField();
        JTextField txtPrice = new JTextField();

        dialog.add(new JLabel("  ISBN:")); dialog.add(txtIsbn);
        dialog.add(new JLabel("  Title:")); dialog.add(txtTitle);
        dialog.add(new JLabel("  Author:")); dialog.add(txtAuthor);
        dialog.add(new JLabel("  Category:")); dialog.add(txtCategory);
        dialog.add(new JLabel("  Quantity:")); dialog.add(txtQty);
        dialog.add(new JLabel("  Price ($):")); dialog.add(txtPrice);

        JButton btnSave = new JButton("Save Book");
        btnSave.addActionListener(e -> {
            try {
                String isbn = txtIsbn.getText();
                String title = txtTitle.getText();
                String author = txtAuthor.getText();
                String category = txtCategory.getText();
                int qty = Integer.parseInt(txtQty.getText());
                double price = Double.parseDouble(txtPrice.getText());

                if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields.");
                    return;
                }

                Book newBook = new Book(0, isbn, title, author, category, qty, price);
                if (bookDAO.addBook(newBook)) {
                    JOptionPane.showMessageDialog(dialog, "Book Added Successfully!");
                    loadBooks();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error adding book. Please check console for details.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid Quantity or Price.");
            }
        });

        dialog.add(new JLabel("")); // Spacer
        dialog.add(btnSave);
        dialog.setVisible(true);
    }

    private void deleteSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row != -1) {
            int bookId = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (bookDAO.deleteBook(bookId)) {
                    loadBooks();
                    JOptionPane.showMessageDialog(this, "Book Deleted");
                } else {
                    JOptionPane.showMessageDialog(this, "Error deleting book");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a book first");
        }
    }

    private void logout() {
        this.dispose();
        new WelcomeFrame().setVisible(true);
    }
}
