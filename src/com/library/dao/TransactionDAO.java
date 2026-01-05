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

    // Return a book
    public boolean returnBook(int transactionId, int bookId) {
        String query = "UPDATE transactions SET return_date = ?, status = 'RETURNED' WHERE transaction_id = ?";
        String updateBookQuery = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(query);
                 PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {
                
                stmt.setDate(1, Date.valueOf(LocalDate.now()));
                stmt.setInt(2, transactionId);
                int rows = stmt.executeUpdate();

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
}
