package com.evoting.service;

import com.evoting.config.DatabaseConfig;
import com.evoting.model.User;
import java.sql.*;

/**
 * Authentication Service - Handles user login, registration, and verification
 */
public class AuthService {
    
    /**
     * Authenticate user with username and password
     */
    public User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setVerified(rs.getBoolean("is_verified"));
                
                // Log the login action
                logAction(user.getUserId(), "LOGIN", "User logged in successfully");
                
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Register new voter
     */
    public boolean register(String username, String password, String fullName, String email) {
        // Validate input
        if (username == null || username.trim().isEmpty() ||
            password == null || password.length() < 6 ||
            fullName == null || fullName.trim().isEmpty() ||
            email == null || !email.contains("@")) {
            System.out.println("Invalid input data!");
            return false;
        }
        
        String query = "INSERT INTO users (username, password, full_name, email, role, is_verified) " +
                      "VALUES (?, ?, ?, ?, 'VOTER', TRUE)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username.trim());
            stmt.setString(2, password);
            stmt.setString(3, fullName.trim());
            stmt.setString(4, email.trim());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println("Registration successful!");
                return true;
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Username or email already exists!");
            } else {
                System.err.println("Registration error: " + e.getMessage());
            }
        }
        
        return false;
    }
    
    /**
     * Log user actions for audit trail
     */
    private void logAction(int userId, String action, String details) {
        String query = "INSERT INTO audit_logs (user_id, action, details) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Logging error: " + e.getMessage());
        }
    }
}