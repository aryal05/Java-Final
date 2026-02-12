package database;

import backend.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DBFetch - Retrieves data from database
 */
public class DBFetch {

    /**
     * Retrieves all questions from database
     * 
     * @return List of all questions
     */
    public static List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM questions";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Question q = new Question(
                        rs.getInt("id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_answer"),
                        rs.getString("difficulty"));
                questions.add(q);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching questions: " + e.getMessage());
            e.printStackTrace();
        }

        return questions;
    }

    /**
     * Retrieves questions by difficulty level
     * 
     * @param difficulty The difficulty level to filter by
     * @return List of questions matching the difficulty
     */
    public static List<Question> getQuestionsByDifficulty(String difficulty) {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM questions WHERE difficulty = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, difficulty);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Question q = new Question(
                        rs.getInt("id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_answer"),
                        rs.getString("difficulty"));
                questions.add(q);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching questions by difficulty: " + e.getMessage());
            e.printStackTrace();
        }

        return questions;
    }

    /**
     * Retrieves top scores from database
     * 
     * @param limit Maximum number of scores to retrieve
     * @return List of score data arrays
     */
    public static List<String[]> getTopScores(int limit) {
        List<String[]> scores = new ArrayList<>();
        String query = "SELECT player_name, score, total_questions, date " +
                "FROM scores ORDER BY score DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String[] scoreData = {
                        rs.getString("player_name"),
                        String.valueOf(rs.getInt("score")),
                        String.valueOf(rs.getInt("total_questions")),
                        rs.getString("date")
                };
                scores.add(scoreData);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching top scores: " + e.getMessage());
            e.printStackTrace();
        }

        return scores;
    }

    /**
     * Retrieves all competitors from database
     * 
     * @return ArrayList of all competitors
     */
    public static ArrayList<Competitor> getAllCompetitors() {
        ArrayList<Competitor> competitors = new ArrayList<>();
        String query = "SELECT * FROM competitors";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("competitor_id");
                Name name = new Name(rs.getString("first_name"), rs.getString("last_name"));
                String level = rs.getString("level");
                String country = rs.getString("country");

                int[] scores = new int[5];
                scores[0] = rs.getInt("score1");
                scores[1] = rs.getInt("score2");
                scores[2] = rs.getInt("score3");
                scores[3] = rs.getInt("score4");
                scores[4] = rs.getInt("score5");

                Competitor competitor;
                switch (level) {
                    case "Beginner":
                        competitor = new BeginnerCompetitor(id, name, country, scores);
                        break;
                    case "Intermediate":
                        competitor = new IntermediateCompetitor(id, name, country, scores);
                        break;
                    case "Expert":
                    case "Advanced":
                        competitor = new AdvancedCompetitor(id, name, country, scores);
                        break;
                    default:
                        competitor = new Competitor(id, name, level, country, scores);
                }

                competitors.add(competitor);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching competitors: " + e.getMessage());
            e.printStackTrace();
        }

        return competitors;
    }

    /**
     * Check if a competitor ID already exists
     * 
     * @param competitorId The ID to check
     * @return true if ID exists, false otherwise
     */
    public static boolean competitorIdExists(int competitorId) {
        String query = "SELECT COUNT(*) FROM competitors WHERE competitor_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, competitorId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking competitor ID: " + e.getMessage());
        }

        return false;
    }

    /**
     * Check if a competitor name already exists
     * 
     * @param name The name to check
     * @return true if name exists, false otherwise
     */
    public static boolean competitorNameExists(String name) {
        String query = "SELECT COUNT(*) FROM competitors WHERE CONCAT(first_name, ' ', last_name) = ? OR first_name = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            pstmt.setString(2, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking competitor name: " + e.getMessage());
        }

        return false;
    }

    /**
     * Retrieves top scores from database with sorting order
     * 
     * @param limit     Maximum number of scores to retrieve
     * @param ascending true for ascending order, false for descending
     * @return List of score data arrays
     */
    public static List<String[]> getTopScores(int limit, boolean ascending) {
        List<String[]> scores = new ArrayList<>();
        String order = ascending ? "ASC" : "DESC";
        String query = "SELECT player_name, score, total_questions, date " +
                "FROM scores ORDER BY score " + order + " LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String[] scoreData = {
                        rs.getString("player_name"),
                        String.valueOf(rs.getInt("score")),
                        String.valueOf(rs.getInt("total_questions")),
                        rs.getString("date")
                };
                scores.add(scoreData);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching top scores: " + e.getMessage());
            e.printStackTrace();
        }

        return scores;
    }

    /**
     * Verify if competitor credentials match (ID, name, country)
     * 
     * @param competitorId The competitor ID
     * @param name         The competitor name
     * @param country      The competitor country
     * @return The level if credentials match, null otherwise
     */
    public static String verifyCompetitorLogin(int competitorId, String name, String country) {
        String query = "SELECT level FROM competitors WHERE competitor_id = ? AND " +
                "(CONCAT(first_name, ' ', last_name) = ? OR first_name = ?) AND country = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, competitorId);
            pstmt.setString(2, name);
            pstmt.setString(3, name);
            pstmt.setString(4, country);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("level");
            }

        } catch (SQLException e) {
            System.err.println("Error verifying competitor login: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get competitor details by ID
     * 
     * @param competitorId The competitor ID
     * @return String array with [name, country, level] or null if not found
     */
    public static String[] getCompetitorById(int competitorId) {
        String query = "SELECT first_name, last_name, country, level FROM competitors WHERE competitor_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, competitorId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String fullName = lastName != null && !lastName.isEmpty() ? firstName + " " + lastName : firstName;
                return new String[] {
                        fullName,
                        rs.getString("country"),
                        rs.getString("level")
                };
            }

        } catch (SQLException e) {
            System.err.println("Error getting competitor by ID: " + e.getMessage());
        }

        return null;
    }
}