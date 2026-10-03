package controllers;

import config.Database;
import models.Admin;
import models.Staff;
import models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthController {
    
    public User login(String username, String password) {
        Connection conn = Database.getConnection();
        String query = "SELECT * FROM user WHERE username = ? AND password = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String id = rs.getString("id_user");
                String role = rs.getString("role");
                
                if (role.equalsIgnoreCase("ADMIN")) {
                    return new Admin(id, username, password);
                } else if (role.equalsIgnoreCase("STAFF")) {
                    return new Staff(id, username, password);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat login: " + e.getMessage());
        }
        return null; 
    }

    
public boolean tambahStaff(String username, String password) {
    Connection conn = Database.getConnection();
    // Kita set ROLE secara otomatis menjadi 'STAFF'
    String query = "INSERT INTO user (username, password, role) VALUES (?, ?, 'STAFF')";
    try {
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, username);
        ps.setString(2, password);
        ps.executeUpdate();
        return true;
    } catch (SQLException e) {
        System.err.println("Gagal tambah staff: " + e.getMessage());
        return false;
    }
}
}