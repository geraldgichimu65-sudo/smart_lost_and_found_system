package ke.chuka.university.lostfound.util;

import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.service.SecurityService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Utility to set up admin account.
 * Creates frankline@chuka.ac.ke as administrator.
 */
public class SetupAdmin {
    public static void main(String[] args) {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            dbManager.initializeSchema();
            
            SecurityService securityService = new SecurityService();
            
            // Check if admin already exists
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement checkStmt = conn.prepareStatement(
                     "SELECT id FROM users WHERE email = ?")) {
                
                checkStmt.setString(1, "frankline@chuka.ac.ke");
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next()) {
                    System.out.println("⚠️  Admin account already exists. Updating role...");
                    
                    try (PreparedStatement updateStmt = conn.prepareStatement(
                         "UPDATE users SET role = 'ADMIN' WHERE email = ?")) {
                        updateStmt.setString(1, "frankline@chuka.ac.ke");
                        updateStmt.executeUpdate();
                    }
                } else {
                    // Create new admin account
                    System.out.println("Creating new admin account...");
                    
                    String salt = securityService.generateSalt();
                    String passwordHash = securityService.hashPassword("Frank@123", salt);
                    
                    try (PreparedStatement insertStmt = conn.prepareStatement(
                         "INSERT INTO users (full_name, email, phone_number, password_hash, password_salt, role, is_active, created_at) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                        
                        insertStmt.setString(1, "Frankline Administrator");
                        insertStmt.setString(2, "frankline@chuka.ac.ke");
                        insertStmt.setString(3, "+254700000000");
                        insertStmt.setString(4, passwordHash);
                        insertStmt.setString(5, salt);
                        insertStmt.setString(6, "ADMIN");
                        insertStmt.setBoolean(7, true);
                        insertStmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
                        
                        insertStmt.executeUpdate();
                        System.out.println("✅ Admin account created successfully!");
                    }
                }
            }
            
            // Verify admin account
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     "SELECT id, full_name, email, role FROM users WHERE email = ?")) {
                
                stmt.setString(1, "frankline@chuka.ac.ke");
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    System.out.println("\n📋 Admin Account Details:");
                    System.out.println("═══════════════════════════════════");
                    System.out.println("ID:    " + rs.getLong("id"));
                    System.out.println("Name:  " + rs.getString("full_name"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Role:  " + rs.getString("role"));
                    System.out.println("═══════════════════════════════════");
                    System.out.println("\n✅ Admin account is ready!");
                    System.out.println("\n🔐 Login Credentials:");
                    System.out.println("Email:    frankline@chuka.ac.ke");
                    System.out.println("Password: Frank@123");
                    System.out.println("\n🚀 You can now run the application!");
                } else {
                    System.err.println("❌ Failed to verify admin account");
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
