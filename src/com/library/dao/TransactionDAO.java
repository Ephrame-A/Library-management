package com.library.dao;

import com.library.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;

public class TransactionDAO {

    // 1. Member requests a book
    public boolean requestBook(int userId, int bookId) {
        // Check if user already has a pending request or active loan
        if (hasActiveTransaction(userId)) {
            System.out.println("User already has an active transaction.");
            return false;
        }

        String query = "INSERT INTO transactions (user_id, book_id, issue_date, due_date, status) VALUES (?, ?, CURDATE(), CURDATE(), 'PENDING')";
        String updateBookQuery = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ? AND quantity > 0";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {
                
                // Reserve the book by decreasing quantity immediately
                updateStmt.setInt(1, bookId);
                int updateRows = updateStmt.executeUpdate();

                if (updateRows > 0) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, bookId);
                    stmt.executeUpdate();
                    conn.commit();
                    return true;
                } else {
                    conn.rollback(); // Out of stock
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

    // Helper to check for active transactions
    public boolean hasActiveTransaction(int userId) {
        String query = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND status IN ('PENDING', 'ISSUED', 'RETURN_PENDING')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 2. Librarian approves the request (Issues the book)
    public boolean approveIssue(int transactionId, int days, int librarianId) {
        // Check if user has any other issued books (Double check)
        int userId = getUserIdByTransactionId(transactionId);
        if (userId != -1 && hasIssuedBook(userId)) {
             System.out.println("User already has an issued book.");
             return false;
        }

        String query = "UPDATE transactions SET status = 'ISSUED', issue_date = ?, due_date = ?, issued_by = ? WHERE transaction_id = ? AND status = 'PENDING'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(days);

            stmt.setDate(1, Date.valueOf(issueDate));
            stmt.setDate(2, Date.valueOf(dueDate));
            stmt.setInt(3, librarianId);
            stmt.setInt(4, transactionId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getUserIdByTransactionId(int transactionId) {
        String query = "SELECT user_id FROM transactions WHERE transaction_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, transactionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private boolean hasIssuedBook(int userId) {
        String query = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND status = 'ISSUED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 3. Librarian rejects the request
    public boolean rejectRequest(int transactionId, int bookId, int librarianId) {
        String query = "UPDATE transactions SET status = 'REJECTED', issued_by = ? WHERE transaction_id = ? AND status = 'PENDING'";
        String restoreQtyQuery = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 PreparedStatement restoreStmt = conn.prepareStatement(restoreQtyQuery)) {
                
                stmt.setInt(1, librarianId);
                stmt.setInt(2, transactionId);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    restoreStmt.setInt(1, bookId);
                    restoreStmt.executeUpdate();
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

    // Get transaction count by status
    public int getTransactionCountByStatus(String status) {
        String query = "SELECT COUNT(*) FROM transactions WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Get transaction count by status for a specific user
    public int getTransactionCountByStatus(int userId, String status) {
        String query = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, status);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Get total books read (returned) by a user
    public int getBooksReadCount(int userId) {
        String query = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND status = 'RETURNED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 4. Member requests to return (or drops off book)
    public boolean requestReturn(int transactionId) {
        String query = "UPDATE transactions SET status = 'RETURN_PENDING' WHERE transaction_id = ? AND status = 'ISSUED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, transactionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Librarian confirms return and calculates fine
    public double confirmReturn(int transactionId, int bookId, int librarianId) {
        String selectQuery = "SELECT due_date FROM transactions WHERE transaction_id = ?";
        String updateQuery = "UPDATE transactions SET return_date = ?, status = 'RETURNED', fine = ?, return_confirmed_by = ? WHERE transaction_id = ?";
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
                updateStmt.setInt(3, librarianId);
                updateStmt.setInt(4, transactionId);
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

    // 6. Mark book as LOST (User pays price)
    public boolean markAsLost(int transactionId, int bookId, int librarianId) {
        String query = "UPDATE transactions SET status = 'LOST', return_confirmed_by = ? WHERE transaction_id = ?";
        // Note: We do NOT increase quantity because the book is lost.
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, librarianId);
            stmt.setInt(2, transactionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // Get all transactions for Librarian
    public java.util.List<Object[]> getAllTransactions() {
        java.util.List<Object[]> list = new java.util.ArrayList<>();
        String query = "SELECT t.transaction_id, t.book_id, u.name, b.title, t.issue_date, t.due_date, t.return_date, t.fine, t.status, " +
                       "l1.name AS issued_by_name, l2.name AS confirmed_by_name " +
                       "FROM transactions t " +
                       "JOIN users u ON t.user_id = u.user_id " +
                       "JOIN books b ON t.book_id = b.book_id " +
                       "LEFT JOIN users l1 ON t.issued_by = l1.user_id " +
                       "LEFT JOIN users l2 ON t.return_confirmed_by = l2.user_id " +
                       "ORDER BY FIELD(t.status, 'PENDING', 'RETURN_PENDING', 'ISSUED', 'RETURNED', 'REJECTED', 'LOST'), t.transaction_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getInt("book_id"),
                    rs.getString("name"),
                    rs.getString("title"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("fine"),
                    rs.getString("status"),
                    rs.getString("issued_by_name"),
                    rs.getString("confirmed_by_name")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get borrowed books for Member (Active or Pending)
    public java.util.List<Object[]> getBorrowedBooks(int userId) {
        java.util.List<Object[]> list = new java.util.ArrayList<>();
        String query = "SELECT t.transaction_id, b.book_id, b.title, t.issue_date, t.due_date, t.status " +
                       "FROM transactions t JOIN books b ON t.book_id = b.book_id " +
                       "WHERE t.user_id = ? AND t.status IN ('ISSUED', 'PENDING', 'RETURN_PENDING')";
        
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
                    rs.getDate("due_date"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
