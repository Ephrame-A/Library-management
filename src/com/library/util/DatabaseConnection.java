package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://127.0.0.1:2017/library_db";
    private static final String USER = "root"; // Default MySQL username
    private static final String PASSWORD = "oopproject"; // Default MySQL password (empty) - CHANGE THIS

    public static Connection getConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("DEBUG: MySQL Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("DEBUG: Failed to connect to MySQL.");
            System.err.println("Error Message: " + e.getMessage());
        }
        return null;
    }
}
