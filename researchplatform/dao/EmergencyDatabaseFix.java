package Com.researchplatform.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class EmergencyDatabaseFix {
    
    public static void main(String[] args) {
        System.out.println("🚨 EMERGENCY DATABASE FIX");
        System.out.println("=========================");
        
        String url = "jdbc:sqlite:research_platform.db";
        
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("✅ Connected to database");
            
            // Drop tables if they exist (clean start)
            System.out.println("🗑️  Cleaning existing tables...");
            try {
                stmt.execute("DROP TABLE IF EXISTS projects");
                stmt.execute("DROP TABLE IF EXISTS researchers");
                System.out.println("✅ Tables dropped");
            } catch (Exception e) {
                System.out.println("ℹ️  No tables to drop");
            }
            
            // Create researchers table
            System.out.println("📋 Creating researchers table...");
            String createResearchers = 
                "CREATE TABLE researchers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "username TEXT UNIQUE NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "department TEXT, " +
                "role TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
            stmt.execute(createResearchers);
            System.out.println("✅ Researchers table created");
            
            // Create projects table
            System.out.println("📋 Creating projects table...");
            String createProjects = 
                "CREATE TABLE projects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "status TEXT DEFAULT 'Planning', " +
                "start_date TEXT, " +
                "end_date TEXT, " +
                "budget REAL, " +
                "created_by INTEGER, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (created_by) REFERENCES researchers (id)" +
                ")";
            stmt.execute(createProjects);
            System.out.println("✅ Projects table created");
            
            // Insert sample researchers
            System.out.println("👥 Inserting sample researchers...");
            String[] insertStatements = {
                "INSERT INTO researchers (full_name, username, email, password, department, role) VALUES ('Admin User', 'admin', 'admin@research.edu', 'admin123', 'Computer Science', 'Administrator')",
                "INSERT INTO researchers (full_name, username, email, password, department, role) VALUES ('Dr. Sarah Johnson', 'sarahj', 'sarah.johnson@research.edu', 'sarah123', 'Biology', 'Senior Researcher')",
                "INSERT INTO researchers (full_name, username, email, password, department, role) VALUES ('Prof. Michael Chen', 'michaelc', 'michael.chen@research.edu', 'michael123', 'Physics', 'Professor')",
                "INSERT INTO researchers (full_name, username, email, password, department, role) VALUES ('Dr. Maria Rodriguez', 'mariar', 'maria.rodriguez@research.edu', 'maria123', 'Chemistry', 'Research Director')"
            };
            
            int successCount = 0;
            for (String sql : insertStatements) {
                try {
                    stmt.executeUpdate(sql);
                    successCount++;
                    // Extract username from SQL for display
                    String username = sql.split("'")[3];
                    System.out.println("✅ Added: " + username);
                } catch (Exception e) {
                    System.err.println("❌ Failed: " + e.getMessage());
                }
            }
            
            System.out.println("✅ Successfully inserted " + successCount + " researchers");
            
            // Verify the data
            System.out.println("\n🔍 VERIFICATION:");
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM researchers");
            if (rs.next()) {
                System.out.println("Total researchers: " + rs.getInt("count"));
            }
            
            ResultSet rs2 = stmt.executeQuery("SELECT username, full_name, role FROM researchers");
            System.out.println("Current researchers:");
            while (rs2.next()) {
                System.out.println("  - " + rs2.getString("username") + " (" + rs2.getString("full_name") + ", " + rs2.getString("role") + ")");
            }
            
            System.out.println("\n🎉 EMERGENCY FIX COMPLETED SUCCESSFULLY!");
            System.out.println("You can now login with:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
            
        } catch (Exception e) {
            System.err.println("❌ EMERGENCY FIX FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}