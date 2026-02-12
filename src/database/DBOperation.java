package database;

import backend.*;
import java.sql.*;

/**
 * DBOperation - Performs database update and delete operations
 */
public class DBOperation {
    
    /**
     * Updates a question in the database
     * @param question The question with updated data
     * @return true if successful, false otherwise
     */
    public static boolean updateQuestion(Question question) {
        String query = "UPDATE questions SET question_text=?, option_a=?, option_b=?, " +
                      "option_c=?, option_d=?, correct_answer=?, difficulty=? WHERE id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, question.getQuestionText());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, question.getCorrectAnswer());
            pstmt.setString(7, question.getDifficulty());
            pstmt.setInt(8, question.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Updates a competitor in the database
     * @param competitor The competitor with updated data
     * @return true if successful, false otherwise
     */
    public static boolean updateCompetitor(Competitor competitor) {
        String query = "UPDATE competitors SET first_name=?, last_name=?, level=?, " +
                      "country=?, score1=?, score2=?, score3=?, score4=?, score5=? " +
                      "WHERE competitor_id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, competitor.getCompetitorName().getFirstName());
            pstmt.setString(2, competitor.getCompetitorName().getLastName());
            pstmt.setString(3, competitor.getLevel());
            pstmt.setString(4, competitor.getCountry());
            
            int[] scores = competitor.getScoreArray();
            for (int i = 0; i < 5; i++) {
                pstmt.setInt(5 + i, scores[i]);
            }
            pstmt.setInt(10, competitor.getCompetitorID());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating competitor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Deletes a question from the database
     * @param id The ID of the question to delete
     * @return true if successful, false otherwise
     */
    public static boolean deleteQuestion(int id) {
        String query = "DELETE FROM questions WHERE id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Deletes a competitor from the database
     * @param id The competitor ID to delete
     * @return true if successful, false otherwise
     */
    public static boolean deleteCompetitor(int id) {
        String query = "DELETE FROM competitors WHERE competitor_id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting competitor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Deletes a score from the database
     * @param id The score ID to delete
     * @return true if successful, false otherwise
     */
    public static boolean deleteScore(int id) {
        String query = "DELETE FROM scores WHERE id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting score: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Gets the total count of questions
     * @return Number of questions in database
     */
    public static int getQuestionCount() {
        String query = "SELECT COUNT(*) as count FROM questions";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting question count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Gets the total count of competitors
     * @return Number of competitors in database
     */
    public static int getCompetitorCount() {
        String query = "SELECT COUNT(*) as count FROM competitors";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting competitor count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
}