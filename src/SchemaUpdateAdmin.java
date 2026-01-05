import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class SchemaUpdateAdmin {
    private static final String URL = "jdbc:mysql://127.0.0.1:2017/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "oopproject"; // Replace with your actual password if different

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // Update users table to include ADMIN role
            String alterUsers = "ALTER TABLE users MODIFY COLUMN role ENUM('MEMBER', 'LIBRARIAN', 'ADMIN') NOT NULL";
            stmt.executeUpdate(alterUsers);
            System.out.println("Schema updated successfully: ADMIN role added to users table.");

            // Optional: Create a default admin user if not exists
            // For simplicity, let's just print that the schema is updated. 
            // The user can manually update a user to ADMIN or we can insert one.
            // Let's insert a default admin for testing.
            String insertAdmin = "INSERT IGNORE INTO users (name, email, password, role) VALUES ('Super Admin', 'admin@library.com', 'admin123', 'ADMIN')";
            stmt.executeUpdate(insertAdmin);
            System.out.println("Default admin user created (admin@library.com / admin123).");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
