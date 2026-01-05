package com.library.dao;

import com.library.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;

public class TransactionDAO {

    // Issue a book to a user
    public boolean issueBook(int userId, int bookId, int days) {
        String query = "INSERT INTO transactions (user_id, book_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'ISSUED')";
        String updateBookQuery = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ? AND quantity > 0";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement stmt = conn.prepareStatement(query);
                 PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {
                
                // 1. Create Transaction
                LocalDate issueDate = LocalDate.now();
                LocalDate dueDate = issueDate.plusDays(days);

                stmt.setInt(1, userId);
                stmt.setInt(2, bookId);
                stmt.setDate(3, Date.valueOf(issueDate));
                stmt.setDate(4, Date.valueOf(dueDate));
                
                int rows = stmt.executeUpdate();

                // 2. Update Book Quantity
                updateStmt.setInt(1, bookId);
                int updateRows = updateStmt.executeUpdate();

                if (rows > 0 && updateRows > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Return a book and calculate fine - returns the fine amount
    public double returnBook(int transactionId, int bookId) {
        String selectQuery = "SELECT due_date FROM transactions WHERE transaction_id = ?";
        String updateQuery = "UPDATE transactions SET return_date = ?, status = 'RETURNED', fine = ? WHERE transaction_id = ?";
        String updateBookQuery = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement selectStmt = conn.prepareStatement(selectQuery);
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                 PreparedStatement updateBookStmt = conn.prepareStatement(updateBookQuery)) {
                
                // 1. Get Due Date to calculate fine
                selectStmt.setInt(1, transactionId);
                ResultSet rs = selectStmt.executeQuery();
                double fine = 0.0;
                if (rs.next()) {
                    LocalDate dueDate = rs.getDate("due_date").toLocalDate();
                    LocalDate returnDate = LocalDate.now();
                    
                    if (returnDate.isAfter(dueDate)) {
                        long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, returnDate);
                        fine = daysOverdue * 1.0; // $1 per day
                    }
                }

                // 2. Update Transaction
                updateStmt.setDate(1, Date.valueOf(LocalDate.now()));
                updateStmt.setDouble(2, fine);
                updateStmt.setInt(3, transactionId);
                int rows = updateStmt.executeUpdate();

                // 3. Update Book Quantity
                updateBookStmt.setInt(1, bookId);
                int updateRows = updateBookStmt.executeUpdate();

                if (rows > 0 && updateRows > 0) {
                    conn.commit();
                    return fine; // Return the fine amount
                } else {
                    conn.rollback();
                    return -1; // Error indicator
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    // Get all active borrowings for a specific user
    public java.util.List<Object[]> getBorrowedBooks(int userId) {
        java.util.List<Object[]> list = new java.util.ArrayList<>();
        String query = "SELECT t.transaction_id, b.book_id, b.title, t.issue_date, t.due_date " +
                       "FROM transactions t JOIN books b ON t.book_id = b.book_id " +
                       "WHERE t.user_id = ? AND t.status = 'ISSUED'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get all transactions for Librarian
    public java.util.List<Object[]> getAllTransactions() {
        java.util.List<Object[]> list = new java.util.ArrayList<>();
        String query = "SELECT t.transaction_id, u.name, b.title, t.issue_date, t.due_date, t.return_date, t.fine, t.status " +
                       "FROM transactions t " +
                       "JOIN users u ON t.user_id = u.user_id " +
                       "JOIN books b ON t.book_id = b.book_id " +
                       "ORDER BY t.transaction_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getString("name"),
                    rs.getString("title"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("fine"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
