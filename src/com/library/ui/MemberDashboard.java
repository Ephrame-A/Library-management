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

    private JPanel statsPanel;

    public MemberDashboard(User user) {
        this.user = user;
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
        UiTheme.applyDefaults();
        initComponents();
        loadBooks("");
        loadBorrowedBooks();
    }

    private void refreshStats() {
        if (statsPanel == null) return;
        statsPanel.removeAll();
        int booksRead = transactionDAO.getBooksReadCount(user.getId());
        int currentlyBorrowed = transactionDAO.getTransactionCountByStatus(user.getId(), "ISSUED");
        int returnPending = transactionDAO.getTransactionCountByStatus(user.getId(), "RETURN_PENDING");
        
        statsPanel.add(createStatCard("Books Read", String.valueOf(booksRead), ACCENT));
        statsPanel.add(createStatCard("Borrowed", String.valueOf(currentlyBorrowed), Color.ORANGE));
        statsPanel.add(createStatCard("Return Pending", String.valueOf(returnPending), Color.CYAN));
        statsPanel.add(createStatCard("Account Status", "Active", Color.GREEN));
        statsPanel.revalidate();
        statsPanel.repaint();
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
        statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 0, 25));
        refreshStats();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UI_FONT_BOLD);
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(Color.BLACK);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        // --- TAB 1: Search & Request ---
        JPanel searchTab = new JPanel(new BorderLayout());
        searchTab.setBackground(BG);
        
        JPanel searchToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        searchToolbar.setBackground(CARD);
        searchToolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 55, 75)));
        
        JLabel lblSearch = new JLabel("Quick Search:");
        lblSearch.setFont(UI_FONT_BOLD.deriveFont(12f));
        lblSearch.setForeground(MUTED);
        
        searchField = new JTextField(25);
        JButton btnSearch = new JButton("Search Library");
        JButton btnRequest = new JButton("Borrow Selected");
        JButton btnLogout = new JButton("Sign Out");
        
        styleGhostButton(btnSearch);
        stylePrimaryButton(btnRequest);
        styleDangerButton(btnLogout);
        
        btnSearch.addActionListener(e -> loadBooks(searchField.getText()));
        btnRequest.addActionListener(e -> requestSelectedBook());
        btnLogout.addActionListener(e -> logout());

        searchToolbar.add(lblSearch);
        searchToolbar.add(searchField);
        searchToolbar.add(btnSearch);
        searchToolbar.add(Box.createHorizontalStrut(20));
        searchToolbar.add(btnRequest);
        searchToolbar.add(Box.createHorizontalStrut(40));
        searchToolbar.add(btnLogout);
        
        searchTab.add(searchToolbar, BorderLayout.NORTH);

        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Category", "Available Qty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);
        JScrollPane booksScroll = new JScrollPane(bookTable);
        booksScroll.getViewport().setBackground(BG);
        booksScroll.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        searchTab.add(booksScroll, BorderLayout.CENTER);
        
        tabbedPane.addTab("  Library Catalog  ", searchTab);

        // --- TAB 2: My Borrowed Books ---
        JPanel myBooksTab = new JPanel(new BorderLayout());
        myBooksTab.setBackground(BG);
        
        JPanel loanToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        loanToolbar.setBackground(CARD);
        loanToolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 55, 75)));
        
        JButton btnReturn = new JButton("Finalize Return");
        stylePrimaryButton(btnReturn);
        btnReturn.addActionListener(e -> returnSelectedBook());
        
        loanToolbar.add(btnReturn);
        myBooksTab.add(loanToolbar, BorderLayout.NORTH);

        String[] borrowedColumns = {"Trans ID", "Book ID", "Title", "Issue Date", "Due Date", "Status"};
        borrowedModel = new DefaultTableModel(borrowedColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        borrowedTable = new JTable(borrowedModel);
        styleTable(borrowedTable);
        JScrollPane borrowedScroll = new JScrollPane(borrowedTable);
        borrowedScroll.getViewport().setBackground(BG);
        borrowedScroll.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        myBooksTab.add(borrowedScroll, BorderLayout.CENTER);
        
        tabbedPane.addTab("  My Loans & History  ", myBooksTab);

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
        refreshStats();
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

            if (transactionDAO.hasActiveTransaction(user.getId())) {
                JOptionPane.showMessageDialog(this, "You already have a pending request or an active loan. Please return your current book first.", "Limit Reached", JOptionPane.WARNING_MESSAGE);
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
        new WelcomeFrame().setVisible(true);
    }
}
