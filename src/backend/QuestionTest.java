package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Question class
 */
@DisplayName("Question Class Tests")
public class QuestionTest {

    private Question question;

    @BeforeEach
    void setUp() {
        question = new Question(1, "What is 2+2?", "3", "4", "5", "6", "B", "Beginner");
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Constructor initializes all fields correctly")
    void testConstructor() {
        assertEquals(1, question.getId());
        assertEquals("What is 2+2?", question.getQuestionText());
        assertEquals("3", question.getOptionA());
        assertEquals("4", question.getOptionB());
        assertEquals("5", question.getOptionC());
        assertEquals("6", question.getOptionD());
        assertEquals("B", question.getCorrectAnswer());
        assertEquals("Beginner", question.getDifficulty());
    }

    // ===== Getter Tests =====

    @Test
    @DisplayName("getId returns correct ID")
    void testGetId() {
        assertEquals(1, question.getId());
    }

    @Test
    @DisplayName("getQuestionText returns correct question text")
    void testGetQuestionText() {
        assertEquals("What is 2+2?", question.getQuestionText());
    }

    @Test
    @DisplayName("getOptionA returns correct option")
    void testGetOptionA() {
        assertEquals("3", question.getOptionA());
    }

    @Test
    @DisplayName("getOptionB returns correct option")
    void testGetOptionB() {
        assertEquals("4", question.getOptionB());
    }

    @Test
    @DisplayName("getOptionC returns correct option")
    void testGetOptionC() {
        assertEquals("5", question.getOptionC());
    }

    @Test
    @DisplayName("getOptionD returns correct option")
    void testGetOptionD() {
        assertEquals("6", question.getOptionD());
    }

    @Test
    @DisplayName("getCorrectAnswer returns correct answer")
    void testGetCorrectAnswer() {
        assertEquals("B", question.getCorrectAnswer());
    }

    @Test
    @DisplayName("getDifficulty returns correct difficulty")
    void testGetDifficulty() {
        assertEquals("Beginner", question.getDifficulty());
    }

    // ===== Setter Tests =====

    @Test
    @DisplayName("setId updates the ID")
    void testSetId() {
        question.setId(99);
        assertEquals(99, question.getId());
    }

    @Test
    @DisplayName("setQuestionText updates question text")
    void testSetQuestionText() {
        question.setQuestionText("What is 3+3?");
        assertEquals("What is 3+3?", question.getQuestionText());
    }

    @Test
    @DisplayName("setOptionA updates option A")
    void testSetOptionA() {
        question.setOptionA("10");
        assertEquals("10", question.getOptionA());
    }

    @Test
    @DisplayName("setOptionB updates option B")
    void testSetOptionB() {
        question.setOptionB("20");
        assertEquals("20", question.getOptionB());
    }

    @Test
    @DisplayName("setOptionC updates option C")
    void testSetOptionC() {
        question.setOptionC("30");
        assertEquals("30", question.getOptionC());
    }

    @Test
    @DisplayName("setOptionD updates option D")
    void testSetOptionD() {
        question.setOptionD("40");
        assertEquals("40", question.getOptionD());
    }

    @Test
    @DisplayName("setCorrectAnswer updates correct answer")
    void testSetCorrectAnswer() {
        question.setCorrectAnswer("C");
        assertEquals("C", question.getCorrectAnswer());
    }

    @Test
    @DisplayName("setDifficulty updates difficulty")
    void testSetDifficulty() {
        question.setDifficulty("Expert");
        assertEquals("Expert", question.getDifficulty());
    }

    // ===== checkAnswer Tests =====

    @Test
    @DisplayName("checkAnswer returns true for correct answer")
    void testCheckAnswerCorrect() {
        assertTrue(question.checkAnswer("B"));
    }

    @Test
    @DisplayName("checkAnswer is case-insensitive")
    void testCheckAnswerCaseInsensitive() {
        assertTrue(question.checkAnswer("b"));
    }

    @Test
    @DisplayName("checkAnswer trims whitespace")
    void testCheckAnswerTrimsWhitespace() {
        assertTrue(question.checkAnswer("  B  "));
    }

    @Test
    @DisplayName("checkAnswer returns false for wrong answer")
    void testCheckAnswerWrong() {
        assertFalse(question.checkAnswer("A"));
    }

    @Test
    @DisplayName("checkAnswer returns false for empty string")
    void testCheckAnswerEmpty() {
        assertFalse(question.checkAnswer(""));
    }
}
