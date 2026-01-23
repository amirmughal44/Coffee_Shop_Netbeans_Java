package CoffeeShopManagementSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Manager for MySQL/XAMPP
 * 
 * @author Dream Brew Coffee Shop
 */
public class DatabaseConnection {
    
    // Database Configuration for XAMPP
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dream_brew_coffee";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Default XAMPP MySQL password (empty)
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Get MySQL database connection
     * @return Connection object or null if connection fails
     */
    public static Connection getConnection() {
        try {
            Class.forName(DRIVER);
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            return conn;
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            System.err.println("Please ensure:");
            System.err.println("1. XAMPP MySQL is running");
            System.err.println("2. Database 'dream_brew_coffee' exists");
            System.err.println("3. MySQL JDBC driver is in classpath");
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        Connection conn = getConnection();
        if (conn != null) {
            try {
                conn.close();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
    
    /**
     * Close database connection
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

