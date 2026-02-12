package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection - Manages database connections
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/QuizDB";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Change as needed

    /**
     * Establishes and returns a database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }

    /**
     * Closes the database connection
     * 
     * @param conn The connection to close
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

    /**
     * Establishes a connection to MySQL server WITHOUT specifying a database.
     * Used for initial database creation when QuizDB doesn't exist yet.
     */
    public static Connection getConnectionWithoutDB() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String serverUrl = "jdbc:mysql://localhost:3306/";
            return DriverManager.getConnection(serverUrl, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }

    /**
     * Tests the database connection
     * 
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}