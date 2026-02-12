package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Manager class
 * Note: Methods requiring database access (loadQuestions, saveScore,
 * saveAsCompetitor, loadCompetitors)
 * are not tested directly. Instead, we use reflection to inject questions for
 * testing quiz logic.
 */
@DisplayName("Manager Class Tests")
public class ManagerTest {

    private Manager manager;

    @BeforeEach
    void setUp() {
        manager = new Manager();
    }

    /**
     * Helper method to inject questions into Manager via reflection
     * (avoids need for database connection)
     */
    private void injectQuestions(List<Question> questions) throws Exception {
        Field questionsField = Manager.class.getDeclaredField("questions");
        questionsField.setAccessible(true);
        questionsField.set(manager, questions);
    }

    /**
     * Creates a list of test questions
     */
    private List<Question> createTestQuestions(int count) {
        List<Question> questions = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            questions.add(new Question(i,
                    "Question " + i + "?",
                    "A" + i, "B" + i, "C" + i, "D" + i,
                    "A", "Beginner"));
        }
        return questions;
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Constructor initializes with zero score and index")
    void testConstructor() {
        assertEquals(0, manager.getScore());
        assertEquals(1, manager.getCurrentQuestionNumber());
    }

    @Test
    @DisplayName("Constructor initializes round scores to zero")
    void testConstructorRoundScores() {
        int[] roundScores = manager.getRoundScores();
        assertNotNull(roundScores);
        assertEquals(5, roundScores.length);
        for (int score : roundScores) {
            assertEquals(0, score);
        }
    }

    // ===== setPlayerInfo / Getters Tests =====

    @Test
    @DisplayName("setPlayerInfo sets all player fields")
    void testSetPlayerInfo() {
        manager.setPlayerInfo(101, "John Doe", "Nepal", "Beginner");
        assertEquals(101, manager.getCompetitorId());
        assertEquals("John Doe", manager.getPlayerName());
        assertEquals("Nepal", manager.getPlayerCountry());
        assertEquals("Beginner", manager.getPlayerLevel());
    }

    @Test
    @DisplayName("setPlayerName updates player name")
    void testSetPlayerName() {
        manager.setPlayerName("Jane");
        assertEquals("Jane", manager.getPlayerName());
    }

    // ===== limitQuestions Tests =====

    @Test
    @DisplayName("limitQuestions trims the question list")
    void testLimitQuestions() throws Exception {
        injectQuestions(createTestQuestions(30));
        manager.limitQuestions(25);
        assertEquals(25, manager.getTotalQuestions());
    }

    @Test
    @DisplayName("limitQuestions does nothing when list is smaller than limit")
    void testLimitQuestionsNoOp() throws Exception {
        injectQuestions(createTestQuestions(10));
        manager.limitQuestions(25);
        assertEquals(10, manager.getTotalQuestions());
    }

    // ===== getCurrentQuestion Tests =====

    @Test
    @DisplayName("getCurrentQuestion returns first question initially")
    void testGetCurrentQuestion() throws Exception {
        List<Question> questions = createTestQuestions(5);
        injectQuestions(questions);
        Question current = manager.getCurrentQuestion();
        assertNotNull(current);
        assertEquals("Question 1?", current.getQuestionText());
    }

    @Test
    @DisplayName("getCurrentQuestion returns null when all questions answered")
    void testGetCurrentQuestionAfterAll() throws Exception {
        List<Question> questions = createTestQuestions(2);
        injectQuestions(questions);
        manager.nextQuestion();
        manager.nextQuestion();
        assertNull(manager.getCurrentQuestion());
    }

    // ===== checkAnswer Tests =====

    @Test
    @DisplayName("checkAnswer increments score for correct answer")
    void testCheckAnswerCorrect() throws Exception {
        injectQuestions(createTestQuestions(5));
        assertTrue(manager.checkAnswer("A"));
        assertEquals(1, manager.getScore());
    }

    @Test
    @DisplayName("checkAnswer does not increment score for wrong answer")
    void testCheckAnswerWrong() throws Exception {
        injectQuestions(createTestQuestions(5));
        assertFalse(manager.checkAnswer("B"));
        assertEquals(0, manager.getScore());
    }

    @Test
    @DisplayName("checkAnswer updates round scores correctly")
    void testCheckAnswerRoundScores() throws Exception {
        injectQuestions(createTestQuestions(10));

        // Answer first 5 questions correctly (Round 1)
        for (int i = 0; i < 5; i++) {
            manager.checkAnswer("A");
            manager.nextQuestion();
        }
        assertEquals(5, manager.getRoundScore(0));

        // Answer next 5 questions, 3 correct (Round 2)
        manager.checkAnswer("A");
        manager.nextQuestion();
        manager.checkAnswer("A");
        manager.nextQuestion();
        manager.checkAnswer("A");
        manager.nextQuestion();
        manager.checkAnswer("B");
        manager.nextQuestion();
        manager.checkAnswer("B");
        manager.nextQuestion();
        assertEquals(3, manager.getRoundScore(1));
    }

    // ===== nextQuestion Tests =====

    @Test
    @DisplayName("nextQuestion advances the question index")
    void testNextQuestion() throws Exception {
        injectQuestions(createTestQuestions(5));
        assertEquals(1, manager.getCurrentQuestionNumber());
        manager.nextQuestion();
        assertEquals(2, manager.getCurrentQuestionNumber());
    }

    // ===== hasMoreQuestions Tests =====

    @Test
    @DisplayName("hasMoreQuestions returns true when questions remain")
    void testHasMoreQuestionsTrue() throws Exception {
        injectQuestions(createTestQuestions(5));
        assertTrue(manager.hasMoreQuestions());
    }

    @Test
    @DisplayName("hasMoreQuestions returns false when all done")
    void testHasMoreQuestionsFalse() throws Exception {
        injectQuestions(createTestQuestions(2));
        manager.nextQuestion();
        manager.nextQuestion();
        assertFalse(manager.hasMoreQuestions());
    }

    // ===== getTotalQuestions Tests =====

    @Test
    @DisplayName("getTotalQuestions returns 0 when no questions loaded")
    void testGetTotalQuestionsNull() {
        assertEquals(0, manager.getTotalQuestions());
    }

    @Test
    @DisplayName("getTotalQuestions returns correct count")
    void testGetTotalQuestions() throws Exception {
        injectQuestions(createTestQuestions(25));
        assertEquals(25, manager.getTotalQuestions());
    }

    // ===== Round-Related Method Tests =====

    @Test
    @DisplayName("getCurrentRound returns 1 initially")
    void testGetCurrentRoundInitial() {
        assertEquals(1, manager.getCurrentRound());
    }

    @Test
    @DisplayName("getCurrentRound advances after 5 questions")
    void testGetCurrentRoundAdvances() throws Exception {
        injectQuestions(createTestQuestions(25));
        for (int i = 0; i < 5; i++)
            manager.nextQuestion();
        assertEquals(2, manager.getCurrentRound());
    }

    @Test
    @DisplayName("getCurrentGroup is alias for getCurrentRound")
    void testGetCurrentGroupAlias() {
        assertEquals(manager.getCurrentRound(), manager.getCurrentGroup());
    }

    @Test
    @DisplayName("getQuestionsPerRound returns 5")
    void testGetQuestionsPerRound() {
        assertEquals(5, manager.getQuestionsPerRound());
    }

    @Test
    @DisplayName("isStartOfNewRound returns false at start")
    void testIsStartOfNewRoundFalse() {
        assertFalse(manager.isStartOfNewRound());
    }

    @Test
    @DisplayName("isStartOfNewRound returns true after 5 questions")
    void testIsStartOfNewRoundTrue() throws Exception {
        injectQuestions(createTestQuestions(25));
        for (int i = 0; i < 5; i++)
            manager.nextQuestion();
        assertTrue(manager.isStartOfNewRound());
    }

    @Test
    @DisplayName("getQuestionInRound returns position within round")
    void testGetQuestionInRound() throws Exception {
        injectQuestions(createTestQuestions(25));
        assertEquals(1, manager.getQuestionInRound());
        manager.nextQuestion();
        assertEquals(2, manager.getQuestionInRound());
        manager.nextQuestion();
        assertEquals(3, manager.getQuestionInRound());
    }

    @Test
    @DisplayName("getQuestionInRound resets to 1 at start of new round")
    void testGetQuestionInRoundReset() throws Exception {
        injectQuestions(createTestQuestions(25));
        for (int i = 0; i < 5; i++)
            manager.nextQuestion();
        assertEquals(1, manager.getQuestionInRound());
    }

    // ===== getRoundScore / getGroupScore Tests =====

    @Test
    @DisplayName("getRoundScore returns 0 for valid index with no answers")
    void testGetRoundScoreDefault() {
        assertEquals(0, manager.getRoundScore(0));
    }

    @Test
    @DisplayName("getRoundScore returns 0 for out-of-range index")
    void testGetRoundScoreOutOfRange() {
        assertEquals(0, manager.getRoundScore(5));
        assertEquals(0, manager.getRoundScore(-1));
    }

    @Test
    @DisplayName("getGroupScore is alias for getRoundScore")
    void testGetGroupScoreAlias() throws Exception {
        injectQuestions(createTestQuestions(5));
        manager.checkAnswer("A");
        assertEquals(manager.getRoundScore(0), manager.getGroupScore(0));
    }

    @Test
    @DisplayName("getGroupScores is alias for getRoundScores")
    void testGetGroupScoresAlias() {
        assertArrayEquals(manager.getRoundScores(), manager.getGroupScores());
    }

    // ===== getOverallScore Tests =====

    @Test
    @DisplayName("getOverallScore calculates average of round scores")
    void testGetOverallScore() throws Exception {
        injectQuestions(createTestQuestions(25));
        // Answer all 25 questions correctly
        for (int i = 0; i < 25; i++) {
            manager.checkAnswer("A");
            manager.nextQuestion();
        }
        // Each round: 5 correct, 5 rounds -> avg = 5.0
        assertEquals(5.0, manager.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 when no answers given")
    void testGetOverallScoreNoAnswers() {
        assertEquals(0.0, manager.getOverallScore(), 0.01);
    }

    // ===== resetQuiz Tests =====

    @Test
    @DisplayName("resetQuiz resets score and question index")
    void testResetQuiz() throws Exception {
        injectQuestions(createTestQuestions(10));
        manager.checkAnswer("A");
        manager.nextQuestion();
        manager.checkAnswer("A");
        manager.nextQuestion();

        manager.resetQuiz();
        assertEquals(0, manager.getScore());
        assertEquals(1, manager.getCurrentQuestionNumber());
    }

    @Test
    @DisplayName("resetQuiz resets all round scores to zero")
    void testResetQuizRoundScores() throws Exception {
        injectQuestions(createTestQuestions(10));
        manager.checkAnswer("A");
        manager.nextQuestion();
        manager.resetQuiz();
        for (int score : manager.getRoundScores()) {
            assertEquals(0, score);
        }
    }

    // ===== getScorePercentage Tests =====

    @Test
    @DisplayName("getScorePercentage returns 0 when no questions")
    void testGetScorePercentageNoQuestions() {
        assertEquals(0.0, manager.getScorePercentage(), 0.01);
    }

    @Test
    @DisplayName("getScorePercentage calculates correctly")
    void testGetScorePercentage() throws Exception {
        injectQuestions(createTestQuestions(10));
        // Answer 5 correct out of 10
        for (int i = 0; i < 5; i++) {
            manager.checkAnswer("A");
            manager.nextQuestion();
        }
        // 5/10 * 100 = 50.0%
        assertEquals(50.0, manager.getScorePercentage(), 0.01);
    }

    @Test
    @DisplayName("getScorePercentage returns 100 for all correct")
    void testGetScorePercentageAllCorrect() throws Exception {
        injectQuestions(createTestQuestions(5));
        for (int i = 0; i < 5; i++) {
            manager.checkAnswer("A");
            manager.nextQuestion();
        }
        assertEquals(100.0, manager.getScorePercentage(), 0.01);
    }

    // ===== CompetitorList Integration Tests =====

    @Test
    @DisplayName("getCompetitorList returns a CompetitorList")
    void testGetCompetitorList() {
        assertNotNull(manager.getCompetitorList());
    }

    @Test
    @DisplayName("findCompetitor returns null when no competitors loaded")
    void testFindCompetitorEmpty() {
        assertNull(manager.findCompetitor(1));
    }
}
