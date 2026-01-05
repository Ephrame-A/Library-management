package com.library.dao;

import com.library.model.Librarian;
import com.library.model.Member;
import com.library.model.User;
import com.library.util.DatabaseConnection;
import java.sql.*;

public class UserDAO {

    public User authenticate(String email, String password) {
        String query = "SELECT * FROM users WHERE email = ? AND password = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int id = rs.getInt("user_id");
                String name = rs.getString("name");
                String role = rs.getString("role");
                
                if ("LIBRARIAN".equals(role)) {
                    return new Librarian(id, name, email, password);
                } else {
                    return new Member(id, name, email, password);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
