package com.library.ui;

import com.library.dao.TransactionDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static com.library.ui.UiTheme.*;

public class TransactionManagementFrame extends JFrame {

    private TransactionDAO transactionDAO;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private int currentLibrarianId;

    public TransactionManagementFrame(int librarianId) {
        this.currentLibrarianId = librarianId;
        UiTheme.applyDefaults();
        transactionDAO = new TransactionDAO();
        initComponents();
        loadTransactions();
    }

    private void initComponents() {
        setTitle("Transaction History & Monitoring");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        primeFrame(this);

        add(new UiTheme.GradientHeader("Circulation Desk", "Approve issues, returns, and lost items"), BorderLayout.NORTH);

        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255,255,255,10)));
        
        JButton btnApprove = new JButton("Approve Issue");
        JButton btnReject = new JButton("Reject Request");
        JButton btnConfirmReturn = new JButton("Confirm Return");
        JButton btnMarkLost = new JButton("Mark as Lost");
        JButton btnRefresh = new JButton("Refresh List");

        stylePrimaryButton(btnApprove);
        styleDangerButton(btnReject);
        stylePrimaryButton(btnConfirmReturn);
        styleDangerButton(btnMarkLost);
        styleGhostButton(btnRefresh);

        btnApprove.addActionListener(e -> approveSelected());
        btnReject.addActionListener(e -> rejectSelected());
        btnConfirmReturn.addActionListener(e -> confirmReturnSelected());
        btnMarkLost.addActionListener(e -> markLostSelected());
        btnRefresh.addActionListener(e -> loadTransactions());

        topPanel.add(btnApprove);
        topPanel.add(btnReject);
        topPanel.add(btnConfirmReturn);
        topPanel.add(btnMarkLost);
        topPanel.add(btnRefresh);

        // Table
        String[] columnNames = {"ID", "Book ID", "User", "Book", "Issue Date", "Due Date", "Return Date", "Fine ($)", "Status", "Issued By", "Confirmed By"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        transactionTable = new JTable(tableModel);
        styleTable(transactionTable);

        JScrollPane scroll = new JScrollPane(transactionTable);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);
        List<Object[]> transactions = transactionDAO.getAllTransactions();
        for (Object[] row : transactions) {
            tableModel.addRow(row);
        }
    }

    private void approveSelected() {
        int row = transactionTable.getSelectedRow();
        if (row != -1) {
            String status = (String) tableModel.getValueAt(row, 8);
            if (!"PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this, "Only PENDING requests can be approved.");
                return;
            }
            int transId = (int) tableModel.getValueAt(row, 0);
            if (transactionDAO.approveIssue(transId, 14, currentLibrarianId)) {
                JOptionPane.showMessageDialog(this, "Book Issued Successfully!");
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Error issuing book.");
            }
        }
    }

    private void rejectSelected() {
        int row = transactionTable.getSelectedRow();
        if (row != -1) {
            String status = (String) tableModel.getValueAt(row, 8);
            if (!"PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this, "Only PENDING requests can be rejected.");
                return;
            }
            int transId = (int) tableModel.getValueAt(row, 0);
            int bookId = (int) tableModel.getValueAt(row, 1);
            if (transactionDAO.rejectRequest(transId, bookId, currentLibrarianId)) {
                JOptionPane.showMessageDialog(this, "Request Rejected.");
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Error rejecting request.");
            }
        }
    }

    private void confirmReturnSelected() {
        int row = transactionTable.getSelectedRow();
        if (row != -1) {
            String status = (String) tableModel.getValueAt(row, 8);
            if (!"RETURN_PENDING".equals(status) && !"ISSUED".equals(status)) {
                JOptionPane.showMessageDialog(this, "Can only return ISSUED or RETURN_PENDING books.");
                return;
            }
            int transId = (int) tableModel.getValueAt(row, 0);
            int bookId = (int) tableModel.getValueAt(row, 1);
            
            double fine = transactionDAO.confirmReturn(transId, bookId, currentLibrarianId);
            if (fine >= 0) {
                JOptionPane.showMessageDialog(this, "Return Confirmed! Fine: $" + fine);
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Error confirming return.");
            }
        }
    }

    private void markLostSelected() {
        int row = transactionTable.getSelectedRow();
        if (row != -1) {
            String status = (String) tableModel.getValueAt(row, 8);
            if ("RETURNED".equals(status) || "REJECTED".equals(status) || "LOST".equals(status)) {
                JOptionPane.showMessageDialog(this, "Cannot mark this transaction as lost.");
                return;
            }
            int transId = (int) tableModel.getValueAt(row, 0);
            int bookId = (int) tableModel.getValueAt(row, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this, "Mark book as LOST? User will be charged the book price.", "Confirm Lost", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (transactionDAO.markAsLost(transId, bookId, currentLibrarianId)) {
                    JOptionPane.showMessageDialog(this, "Book marked as LOST.");
                    loadTransactions();
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating status.");
                }
            }
        }
    }
}
