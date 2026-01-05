package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://127.0.0.1:2017/library_db";
    private static final String USER = "root"; // Default MySQL username
    private static final String PASSWORD = "oopproject"; // Default MySQL password (empty) - CHANGE THIS

    private static Connection connection = null;

    // Private constructor for Singleton pattern
    private DatabaseConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Load MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("DEBUG: Connection established to " + URL);
            } catch (ClassNotFoundException e) {
                System.err.println("DEBUG: MySQL Driver not found! Make sure the JAR is in the classpath.");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("DEBUG: Failed to connect to MySQL. Check if the server is running and credentials are correct.");
                System.err.println("Error Message: " + e.getMessage());
            }
        }
        return connection;
    }
}
