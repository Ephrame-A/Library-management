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
    private JTable borrowedTable;
    private DefaultTableModel tableModel;
    private DefaultTableModel borrowedModel;
    private JTextField searchField;

    public MemberDashboard(User user) {
        this.user = user;
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
        initComponents();
        loadBooks("");
        loadBorrowedBooks();
    }

    private void initComponents() {
        setTitle("Member Dashboard - " + user.getName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // --- TAB 1: Search & Borrow ---
        JPanel searchPanel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnBorrow = new JButton("Borrow Selected Book");
        
        btnSearch.addActionListener(e -> loadBooks(searchField.getText()));
        btnBorrow.addActionListener(e -> borrowSelectedBook());

        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);
        topPanel.add(btnSearch);
        topPanel.add(btnBorrow);
        searchPanel.add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Available Qty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        searchPanel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        tabbedPane.addTab("Search & Borrow", searchPanel);

        // --- TAB 2: My Borrowed Books ---
        JPanel myBooksPanel = new JPanel(new BorderLayout());
        JPanel myBooksTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnReturn = new JButton("Return Selected Book");
        btnReturn.addActionListener(e -> returnSelectedBook());
        myBooksTop.add(btnReturn);
        myBooksPanel.add(myBooksTop, BorderLayout.NORTH);

        String[] borrowedColumns = {"Trans ID", "Book ID", "Title", "Issue Date", "Due Date"};
        borrowedModel = new DefaultTableModel(borrowedColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        borrowedTable = new JTable(borrowedModel);
        myBooksPanel.add(new JScrollPane(borrowedTable), BorderLayout.CENTER);
        tabbedPane.addTab("My Borrowed Books", myBooksPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Logout at the bottom
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnLogout);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadBooks(String keyword) {
        tableModel.setRowCount(0);
        List<Book> books = (keyword == null || keyword.isEmpty()) ? bookDAO.getAllBooks() : bookDAO.searchBooks(keyword);
        for (Book b : books) {
            tableModel.addRow(new Object[]{b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity()});
        }
    }

    private void loadBorrowedBooks() {
        borrowedModel.setRowCount(0);
        List<Object[]> borrowed = transactionDAO.getBorrowedBooks(user.getId());
        for (Object[] row : borrowed) {
            borrowedModel.addRow(row);
        }
    }

    private void borrowSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row != -1) {
            int bookId = (int) tableModel.getValueAt(row, 0);
            int qty = (int) tableModel.getValueAt(row, 5);

            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Out of stock.");
                return;
            }

            if (transactionDAO.issueBook(user.getId(), bookId, 14)) {
                JOptionPane.showMessageDialog(this, "Borrowed successfully!");
                loadBooks(searchField.getText());
                loadBorrowedBooks();
            } else {
                JOptionPane.showMessageDialog(this, "Error borrowing book.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a book first.");
        }
    }

    private void returnSelectedBook() {
        int row = borrowedTable.getSelectedRow();
        if (row != -1) {
            int transId = (int) borrowedModel.getValueAt(row, 0);
            int bookId = (int) borrowedModel.getValueAt(row, 1);

            double fine = transactionDAO.returnBook(transId, bookId);
            if (fine >= 0) {
                String message = "Book returned successfully!";
                if (fine > 0) {
                    message += String.format("\nOverdue fine: $%.2f", fine);
                } else {
                    message += "\nNo fine - returned on time.";
                }
                JOptionPane.showMessageDialog(this, message);
                loadBooks(searchField.getText());
                loadBorrowedBooks();
            } else {
                JOptionPane.showMessageDialog(this, "Error returning book.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a borrowed book first.");
        }
    }

    private void logout() {
        this.dispose();
        new LoginFrame().setVisible(true);
    }
}
