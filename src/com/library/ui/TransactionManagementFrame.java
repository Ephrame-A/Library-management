package com.library.ui;

import com.library.dao.TransactionDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransactionManagementFrame extends JFrame {

    private TransactionDAO transactionDAO;
    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public TransactionManagementFrame() {
        transactionDAO = new TransactionDAO();
        initComponents();
        loadTransactions();
    }

    private void initComponents() {
        setTitle("Transaction History & Monitoring");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh List");
        btnRefresh.addActionListener(e -> loadTransactions());
        topPanel.add(btnRefresh);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"ID", "User", "Book", "Issue Date", "Due Date", "Return Date", "Fine ($)", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        transactionTable = new JTable(tableModel);
        add(new JScrollPane(transactionTable), BorderLayout.CENTER);
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);
        List<Object[]> transactions = transactionDAO.getAllTransactions();
        for (Object[] row : transactions) {
            tableModel.addRow(row);
        }
    }
}
