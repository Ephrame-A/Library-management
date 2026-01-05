package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Book;
import com.library.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MemberDashboard extends JFrame {
    
    private User user;
    private BookDAO bookDAO;
    private TransactionDAO transactionDAO;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public MemberDashboard(User user) {
        this.user = user;
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
        initComponents();
        loadBooks("");
    }

    private void initComponents() {
        setTitle("Member Dashboard - " + user.getName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel (Search and Actions)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnBorrow = new JButton("Borrow Selected Book");
        JButton btnLogout = new JButton("Logout");

        btnSearch.addActionListener(e -> loadBooks(searchField.getText()));
        btnBorrow.addActionListener(e -> borrowSelectedBook());
        btnLogout.addActionListener(e -> logout());

        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);
        topPanel.add(btnSearch);
        topPanel.add(btnBorrow);
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel (Book List)
        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Available Qty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(tableModel);
        add(new JScrollPane(bookTable), BorderLayout.CENTER);
    }

    private void loadBooks(String keyword) {
        tableModel.setRowCount(0);
        List<Book> books;
        if (keyword == null || keyword.isEmpty()) {
            books = bookDAO.getAllBooks();
        } else {
            books = bookDAO.searchBooks(keyword);
        }
        
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity()
            });
        }
    }

    private void borrowSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row != -1) {
            int bookId = (int) tableModel.getValueAt(row, 0);
            int qty = (int) tableModel.getValueAt(row, 5);

            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "This book is currently out of stock.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Do you want to borrow this book for 14 days?", "Confirm Borrow", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (transactionDAO.issueBook(user.getId(), bookId, 14)) {
                    JOptionPane.showMessageDialog(this, "Book borrowed successfully!");
                    loadBooks(searchField.getText());
                } else {
                    JOptionPane.showMessageDialog(this, "Error processing request.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a book from the list.");
        }
    }

    private void logout() {
        this.dispose();
        new LoginFrame().setVisible(true);
    }
}
