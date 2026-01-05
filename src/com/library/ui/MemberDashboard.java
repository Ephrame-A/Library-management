package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Book;
import com.library.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static com.library.ui.UiTheme.*;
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
        UiTheme.applyDefaults();
        initComponents();
        loadBooks("");
        loadBorrowedBooks();
    }

    private void initComponents() {
        setTitle("Member Dashboard - " + user.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        primeFrame(this);

        add(new UiTheme.GradientHeader("Discover & Borrow", "Request books and track your loans"), BorderLayout.NORTH);

        // Stats Panel for Member
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        statsPanel.add(createStatCard("Books Read", "14", ACCENT));
        statsPanel.add(createStatCard("Currently Borrowed", "2", Color.ORANGE));
        statsPanel.add(createStatCard("Overdue", "0", Color.GREEN));
        statsPanel.add(createStatCard("Account Status", "Active", Color.CYAN));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG);
        tabbedPane.setForeground(TEXT);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // --- TAB 1: Search & Request ---
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(BG);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255,255,255,10)));
        
        searchField = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnRequest = new JButton("Request Book");
        JButton btnLogout = new JButton("Logout");
        
        styleGhostButton(btnSearch);
        stylePrimaryButton(btnRequest);
        styleGhostButton(btnLogout);
        
        btnSearch.addActionListener(e -> loadBooks(searchField.getText()));
        btnRequest.addActionListener(e -> requestSelectedBook());
        btnLogout.addActionListener(e -> logout());

        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);
        topPanel.add(btnSearch);
        topPanel.add(btnRequest);
        topPanel.add(btnLogout);
        searchPanel.add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Available Qty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);
        JScrollPane booksScroll = new JScrollPane(bookTable);
        booksScroll.getViewport().setBackground(CARD);
        booksScroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        searchPanel.add(booksScroll, BorderLayout.CENTER);
        tabbedPane.addTab("Search & Request", searchPanel);

        // --- TAB 2: My Borrowed Books ---
        JPanel myBooksPanel = new JPanel(new BorderLayout());
        myBooksPanel.setBackground(BG);
        JPanel myBooksTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        myBooksTop.setBackground(CARD);
        myBooksTop.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255,255,255,10)));
        
        JButton btnReturn = new JButton("Return / Drop Off");
        stylePrimaryButton(btnReturn);
        btnReturn.addActionListener(e -> returnSelectedBook());
        myBooksTop.add(btnReturn);
        myBooksPanel.add(myBooksTop, BorderLayout.NORTH);

        String[] borrowedColumns = {"Trans ID", "Book ID", "Title", "Issue Date", "Due Date", "Status"};
        borrowedModel = new DefaultTableModel(borrowedColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        borrowedTable = new JTable(borrowedModel);
        styleTable(borrowedTable);
        JScrollPane borrowedScroll = new JScrollPane(borrowedTable);
        borrowedScroll.getViewport().setBackground(CARD);
        borrowedScroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        myBooksPanel.add(borrowedScroll, BorderLayout.CENTER);
        tabbedPane.addTab("My Books", myBooksPanel);

        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setBackground(BG);
        mainWrapper.add(statsPanel, BorderLayout.NORTH);
        mainWrapper.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainWrapper, BorderLayout.CENTER);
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

    private void requestSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row != -1) {
            int bookId = (int) tableModel.getValueAt(row, 0);
            int qty = (int) tableModel.getValueAt(row, 5);

            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Out of stock.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Request this book? You must pick it up from the library.", "Confirm Request", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (transactionDAO.requestBook(user.getId(), bookId)) {
                    JOptionPane.showMessageDialog(this, "Request sent! Please visit the library to pick up your book.");
                    loadBooks(searchField.getText());
                    loadBorrowedBooks();
                } else {
                    JOptionPane.showMessageDialog(this, "Error requesting book.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a book first.");
        }
    }

    private void returnSelectedBook() {
        int row = borrowedTable.getSelectedRow();
        if (row != -1) {
            int transId = (int) borrowedModel.getValueAt(row, 0);
            String status = (String) borrowedModel.getValueAt(row, 5);

            if ("PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this, "This book hasn't been issued yet.");
                return;
            }
            if ("RETURN_PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this, "Return already requested. Please hand the book to a librarian.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Request to return this book?", "Confirm Return", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (transactionDAO.requestReturn(transId)) {
                    JOptionPane.showMessageDialog(this, "Return requested! Please hand the book to a librarian to finalize.");
                    loadBorrowedBooks();
                } else {
                    JOptionPane.showMessageDialog(this, "Error requesting return.");
                }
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
