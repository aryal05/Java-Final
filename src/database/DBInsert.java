package database;

import backend.*;
import java.sql.*;

/**
 * DBInsert - Inserts data into database
 */
public class DBInsert {
    
    /**
     * Inserts a question into the database
     * @param question The question to insert
     * @return true if successful, false otherwise
     */
    public static boolean insertQuestion(Question question) {
        String query = "INSERT INTO questions (question_text, option_a, option_b, " +
                      "option_c, option_d, correct_answer, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, question.getQuestionText());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, question.getCorrectAnswer());
            pstmt.setString(7, question.getDifficulty());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error inserting question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Inserts a score into the database
     * @param playerName Name of the player
     * @param score Score achieved
     * @param totalQuestions Total number of questions
     * @return true if successful, false otherwise
     */
    public static boolean insertScore(String playerName, int score, int totalQuestions) {
        String query = "INSERT INTO scores (player_name, score, total_questions) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, playerName);
            pstmt.setInt(2, score);
            pstmt.setInt(3, totalQuestions);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error inserting score: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Inserts a competitor into the database
     * @param competitor The competitor to insert
     * @return true if successful, false otherwise
     */
    public static boolean insertCompetitor(Competitor competitor) {
        String query = "INSERT INTO competitors (competitor_id, first_name, last_name, " +
                      "level, country, score1, score2, score3, score4, score5) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, competitor.getCompetitorID());
            pstmt.setString(2, competitor.getCompetitorName().getFirstName());
            pstmt.setString(3, competitor.getCompetitorName().getLastName());
            pstmt.setString(4, competitor.getLevel());
            pstmt.setString(5, competitor.getCountry());
            
            int[] scores = competitor.getScoreArray();
            for (int i = 0; i < 5; i++) {
                pstmt.setInt(6 + i, scores[i]);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error inserting competitor: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Inserts sample questions from CSV file into the database
     */
    public static void insertSampleQuestions() {
        try {
            // Read CSV file from questions.csv
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.FileReader("questions.csv")
            );
            
            String line;
            boolean firstLine = true;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                // Skip header line
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                
                // Parse CSV line
                String[] data = line.split(",");
                if (data.length >= 7) {
                    String difficulty = data[0].trim();
                    String questionText = data[1].trim();
                    String optionA = data[2].trim();
                    String optionB = data[3].trim();
                    String optionC = data[4].trim();
                    String optionD = data[5].trim();
                    String correctAnswer = data[6].trim();
                    
                    Question q = new Question(0, questionText, optionA, optionB, 
                                             optionC, optionD, correctAnswer, difficulty);
                    
                    if (insertQuestion(q)) {
                        count++;
                    }
                }
            }
            
            reader.close();
            System.out.println("Successfully inserted " + count + " questions from CSV file");
            
        } catch (java.io.FileNotFoundException e) {
            System.err.println("questions.csv file not found. Using default sample questions.");
            insertDefaultQuestions();
        } catch (java.io.IOException e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
            insertDefaultQuestions();
        }
    }
    
    /**
     * Inserts default questions if CSV file is not available
     */
    private static void insertDefaultQuestions() {
        Question[] sampleQuestions = {
            new Question(0, "Which planet is known as the Red Planet?", "Earth", "Mars", "Venus", "Jupiter", "B", "Beginner"),
            new Question(0, "How many days are there in a week?", "5", "6", "7", "8", "C", "Beginner"),
            new Question(0, "What color do you get by mixing red and blue?", "Green", "Purple", "Orange", "Yellow", "B", "Beginner"),
            new Question(0, "Which animal is known as the King of the Jungle?", "Tiger", "Elephant", "Lion", "Bear", "C", "Beginner"),
            new Question(0, "What is the freezing point of water?", "100°C", "50°C", "0°C", "-10°C", "C", "Beginner"),
            new Question(0, "Which gas is most abundant in Earth's atmosphere?", "Oxygen", "Nitrogen", "Carbon dioxide", "Hydrogen", "B", "Intermediate"),
            new Question(0, "What is the square root of 144?", "10", "11", "12", "14", "C", "Intermediate"),
            new Question(0, "Who invented the telephone?", "Thomas Edison", "Alexander Graham Bell", "Nikola Tesla", "Einstein", "B", "Intermediate"),
            new Question(0, "Time complexity of binary search is", "O(n)", "O(log n)", "O(n²)", "O(1)", "B", "Expert"),
            new Question(0, "Which sorting algorithm is stable?", "Quick Sort", "Heap Sort", "Merge Sort", "Selection Sort", "C", "Expert")
        };
        
        for (Question q : sampleQuestions) {
            insertQuestion(q);
        }
        System.out.println("Default sample questions inserted successfully");
    }
    
    /**
     * Inserts sample competitors into the database
     * Currently disabled - no default competitors
     */
    public static void insertSampleCompetitors() {
        // No sample competitors - users will register themselves
        System.out.println("No sample competitors to insert. Users will register through the app.");
    }
}