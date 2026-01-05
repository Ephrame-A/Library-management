package com.library.util;

import java.sql.Connection;
import java.sql.Statement;

public class SchemaUpdate {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            String sql = "ALTER TABLE transactions MODIFY COLUMN status ENUM('PENDING', 'ISSUED', 'RETURN_PENDING', 'RETURNED', 'REJECTED') DEFAULT 'PENDING'";
            stmt.executeUpdate(sql);
            System.out.println("Schema updated successfully: ENUM values added.");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
