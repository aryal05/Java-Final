package database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * DBCreate - Creates database and tables
 */
public class DBCreate {
    
    /**
     * Creates the QuizDB database
     */
    public static void createDatabase() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            String createDB = "CREATE DATABASE IF NOT EXISTS QuizDB";
            stmt.executeUpdate(createDB);
            System.out.println("Database created successfully");
            
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Drops and recreates all tables (CAUTION: Deletes existing data!)
     */
    public static void resetDatabase() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Drop existing tables
            stmt.executeUpdate("DROP TABLE IF EXISTS questions");
            stmt.executeUpdate("DROP TABLE IF EXISTS scores");
            stmt.executeUpdate("DROP TABLE IF EXISTS competitors");
            System.out.println("Old tables dropped successfully");
            
            // Recreate tables
            createTables();
            
        } catch (SQLException e) {
            System.err.println("Error resetting database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates all required tables for the quiz application
     */
    public static void createTables() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Questions table
            String createQuestionsTable = "CREATE TABLE IF NOT EXISTS questions (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "question_text VARCHAR(500) NOT NULL, " +
                    "option_a VARCHAR(200) NOT NULL, " +
                    "option_b VARCHAR(200) NOT NULL, " +
                    "option_c VARCHAR(200) NOT NULL, " +
                    "option_d VARCHAR(200) NOT NULL, " +
                    "correct_answer CHAR(1) NOT NULL, " +
                    "difficulty VARCHAR(20) NOT NULL)";
            
            stmt.executeUpdate(createQuestionsTable);
            System.out.println("Questions table created successfully");
            
            // Scores table
            String createScoresTable = "CREATE TABLE IF NOT EXISTS scores (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "player_name VARCHAR(100) NOT NULL, " +
                    "score INT NOT NULL, " +
                    "total_questions INT NOT NULL, " +
                    "date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            
            stmt.executeUpdate(createScoresTable);
            System.out.println("Scores table created successfully");
            
            // Competitors table
            String createCompetitorsTable = "CREATE TABLE IF NOT EXISTS competitors (" +
                    "competitor_id INT PRIMARY KEY, " +
                    "first_name VARCHAR(100) NOT NULL, " +
                    "last_name VARCHAR(100) NOT NULL, " +
                    "level VARCHAR(20) NOT NULL, " +
                    "country VARCHAR(50) NOT NULL, " +
                    "score1 INT, " +
                    "score2 INT, " +
                    "score3 INT, " +
                    "score4 INT, " +
                    "score5 INT)";
            
            stmt.executeUpdate(createCompetitorsTable);
            System.out.println("Competitors table created successfully");
            
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }
}