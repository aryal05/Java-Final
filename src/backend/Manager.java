package backend;

import database.*;
import java.util.Collections;
import java.util.List;

/**
 * Manager class - manages quiz operations and competitor data
 * Scoring system: 25 questions divided into 5 rounds of 5
 * Each round score is calculated, then overall score is the average
 */
public class Manager {
    private List<Question> questions;
    private int currentQuestionIndex;
    private int score;
    private String playerName;
    private int competitorId;
    private String playerCountry;
    private String playerLevel;
    private CompetitorList competitorList;

    // Scores for each round of 5 questions
    private int[] roundScores = new int[5];
    private static final int QUESTIONS_PER_ROUND = 5;
    private static final int TOTAL_ROUNDS = 5;

    public Manager() {
        this.currentQuestionIndex = 0;
        this.score = 0;
        this.competitorList = new CompetitorList();
        for (int i = 0; i < 5; i++) {
            roundScores[i] = 0;
        }
    }

    // Set player info from login
    public void setPlayerInfo(int id, String name, String country, String level) {
        this.competitorId = id;
        this.playerName = name;
        this.playerCountry = country;
        this.playerLevel = level;
    }

    // Quiz-related methods
    public void loadQuestions(String difficulty) {
        if (difficulty == null || difficulty.equals("All")) {
            questions = DBFetch.getAllQuestions();
        } else {
            // Map "Advanced" to "Expert" for backward compatibility
            if (difficulty.equals("Advanced")) {
                difficulty = "Expert";
            }
            questions = DBFetch.getQuestionsByDifficulty(difficulty);
        }
        Collections.shuffle(questions);
    }

    // Limit questions to a specific number (e.g., 25 for 5 groups of 5)
    public void limitQuestions(int limit) {
        if (questions != null && questions.size() > limit) {
            questions = questions.subList(0, limit);
        }
    }

    public Question getCurrentQuestion() {
        if (currentQuestionIndex < questions.size()) {
            return questions.get(currentQuestionIndex);
        }
        return null;
    }

    public boolean checkAnswer(String answer) {
        Question current = getCurrentQuestion();
        if (current != null && current.checkAnswer(answer)) {
            score++;
            // Update the round score
            int roundIndex = currentQuestionIndex / QUESTIONS_PER_ROUND;
            if (roundIndex < TOTAL_ROUNDS) {
                roundScores[roundIndex]++;
            }
            return true;
        }
        return false;
    }

    public void nextQuestion() {
        currentQuestionIndex++;
    }

    public boolean hasMoreQuestions() {
        return currentQuestionIndex < questions.size();
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return questions != null ? questions.size() : 0;
    }

    public int getCurrentQuestionNumber() {
        return currentQuestionIndex + 1;
    }

    // Get score for a specific round (0-4)
    public int getRoundScore(int roundIndex) {
        if (roundIndex >= 0 && roundIndex < TOTAL_ROUNDS) {
            return roundScores[roundIndex];
        }
        return 0;
    }

    // Alias for backward compatibility
    public int getGroupScore(int groupIndex) {
        return getRoundScore(groupIndex);
    }

    // Get all round scores
    public int[] getRoundScores() {
        return roundScores;
    }

    // Alias for backward compatibility
    public int[] getGroupScores() {
        return roundScores;
    }

    // Get the current round number (1-5)
    public int getCurrentRound() {
        return (currentQuestionIndex / QUESTIONS_PER_ROUND) + 1;
    }

    // Alias for backward compatibility
    public int getCurrentGroup() {
        return getCurrentRound();
    }

    // Get questions per round
    public int getQuestionsPerRound() {
        return QUESTIONS_PER_ROUND;
    }

    // Check if current question is the first of a new round
    public boolean isStartOfNewRound() {
        return currentQuestionIndex > 0 && currentQuestionIndex % QUESTIONS_PER_ROUND == 0;
    }

    // Get the question number within the current round (1-5)
    public int getQuestionInRound() {
        return (currentQuestionIndex % QUESTIONS_PER_ROUND) + 1;
    }

    // Calculate overall score as average of round scores
    public double getOverallScore() {
        int total = 0;
        for (int rs : roundScores) {
            total += rs;
        }
        return (double) total / TOTAL_ROUNDS;
    }

    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getCompetitorId() {
        return competitorId;
    }

    public String getPlayerCountry() {
        return playerCountry;
    }

    public String getPlayerLevel() {
        return playerLevel;
    }

    public void saveScore() {
        if (playerName != null && !playerName.isEmpty()) {
            DBInsert.insertScore(playerName, score, getTotalQuestions());
        }
    }

    public void saveAsCompetitor(String level) {
        if (playerName != null && !playerName.isEmpty()) {
            Name name = new Name(playerName);

            Competitor competitor;
            switch (level) {
                case "Beginner":
                    competitor = new BeginnerCompetitor(competitorId, name, playerCountry, roundScores);
                    break;
                case "Intermediate":
                    competitor = new IntermediateCompetitor(competitorId, name, playerCountry, roundScores);
                    break;
                case "Expert":
                case "Advanced":
                    competitor = new AdvancedCompetitor(competitorId, name, playerCountry, roundScores);
                    break;
                default:
                    competitor = new BeginnerCompetitor(competitorId, name, playerCountry, roundScores);
            }

            // Check if competitor already exists - update instead of insert
            if (DBFetch.competitorIdExists(competitorId)) {
                DBOperation.updateCompetitor(competitor);
            } else {
                DBInsert.insertCompetitor(competitor);
            }
        }
    }

    public void resetQuiz() {
        currentQuestionIndex = 0;
        score = 0;
        for (int i = 0; i < 5; i++) {
            roundScores[i] = 0;
        }
    }

    public double getScorePercentage() {
        if (getTotalQuestions() == 0)
            return 0;
        return (score * 100.0) / getTotalQuestions();
    }

    // Competitor-related methods
    public void loadCompetitors() {
        competitorList.loadFromDatabase();
    }

    public CompetitorList getCompetitorList() {
        return competitorList;
    }

    public String generateCompetitorReport() {
        return competitorList.generateReport();
    }

    public Competitor findCompetitor(int id) {
        return competitorList.findCompetitor(id);
    }
}