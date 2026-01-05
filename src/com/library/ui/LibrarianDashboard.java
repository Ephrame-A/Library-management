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
    private JTable bookTable;
    private DefaultTableModel tableModel;

    public LibrarianDashboard(User user) {
        this.user = user;
        this.bookDAO = new BookDAO();
        UiTheme.applyDefaults();
        initComponents();
        loadBooks();
    }

    private void initComponents() {
        setTitle("Librarian Dashboard - " + user.getName());
        setSize(960, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        primeFrame(this);

        // Header
        add(new UiTheme.GradientHeader("Library Control", "Manage inventory, staff, and transactions"), BorderLayout.NORTH);

        // Top Panel (Actions)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JButton btnAddBook = new JButton("Add New Book");
        JButton btnDeleteBook = new JButton("Delete Selected Book");
        JButton btnManageUsers = new JButton("Manage Users");
        JButton btnViewTransactions = new JButton("View Transactions");
        JButton btnLogout = new JButton("Logout");

        stylePrimaryButton(btnAddBook);
        styleGhostButton(btnDeleteBook);
        styleGhostButton(btnManageUsers);
        styleGhostButton(btnViewTransactions);
        styleGhostButton(btnLogout);
        
        btnAddBook.addActionListener(e -> showAddBookDialog());
        btnDeleteBook.addActionListener(e -> deleteSelectedBook());
        btnManageUsers.addActionListener(e -> new UserManagementFrame(this.user).setVisible(true));
        btnViewTransactions.addActionListener(e -> new TransactionManagementFrame(this.user.getId()).setVisible(true));
        btnLogout.addActionListener(e -> logout());

        topPanel.add(btnAddBook);
        topPanel.add(btnDeleteBook);
        topPanel.add(btnManageUsers);
        topPanel.add(btnViewTransactions);
        topPanel.add(btnLogout);

        // Center Panel (Book List)
        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Qty", "Price ($)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);

        JScrollPane scroll = new JScrollPane(bookTable);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void loadBooks() {
        tableModel.setRowCount(0); // Clear existing data
        List<Book> books = bookDAO.getAllBooks();
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity(), b.getPrice()
            });
        }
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
        new LoginFrame().setVisible(true);
    }
}
