import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class SchemaUpdateRealistic {
    private static final String URL = "jdbc:mysql://127.0.0.1:2017/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "oopproject";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // 1. Add price to books table
            try {
                String alterBooks = "ALTER TABLE books ADD COLUMN price DECIMAL(10, 2) DEFAULT 0.00";
                stmt.executeUpdate(alterBooks);
                System.out.println("Schema updated: 'price' column added to books.");
            } catch (SQLException e) {
                System.out.println("Notice: 'price' column might already exist.");
            }

            // 2. Add issued_by and return_confirmed_by to transactions table
            try {
                String alterTransactions1 = "ALTER TABLE transactions ADD COLUMN issued_by INT DEFAULT NULL";
                String alterTransactions2 = "ALTER TABLE transactions ADD COLUMN return_confirmed_by INT DEFAULT NULL";
                String addFK1 = "ALTER TABLE transactions ADD CONSTRAINT fk_issued_by FOREIGN KEY (issued_by) REFERENCES users(user_id)";
                String addFK2 = "ALTER TABLE transactions ADD CONSTRAINT fk_return_by FOREIGN KEY (return_confirmed_by) REFERENCES users(user_id)";
                
                stmt.executeUpdate(alterTransactions1);
                stmt.executeUpdate(alterTransactions2);
                stmt.executeUpdate(addFK1);
                stmt.executeUpdate(addFK2);
                System.out.println("Schema updated: Librarian tracking columns added to transactions.");
            } catch (SQLException e) {
                System.out.println("Notice: Transaction columns might already exist.");
            }

            // 3. Update ENUM for transactions status to include 'LOST'
            try {
                String alterEnum = "ALTER TABLE transactions MODIFY COLUMN status ENUM('PENDING', 'ISSUED', 'RETURN_PENDING', 'RETURNED', 'REJECTED', 'LOST') NOT NULL";
                stmt.executeUpdate(alterEnum);
                System.out.println("Schema updated: 'LOST' status added to transactions.");
            } catch (SQLException e) {
                System.out.println("Notice: ENUM update failed or already exists.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
