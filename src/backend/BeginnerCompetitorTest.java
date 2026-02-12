package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the BeginnerCompetitor class
 */
@DisplayName("BeginnerCompetitor Class Tests")
public class BeginnerCompetitorTest {

    private Name name;

    @BeforeEach
    void setUp() {
        name = new Name("Alice", "Smith");
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Three-argument constructor sets level to Beginner")
    void testThreeArgConstructor() {
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal");
        assertEquals(1, bc.getCompetitorID());
        assertEquals("Alice Smith", bc.getCompetitorName().getFullName());
        assertEquals("Beginner", bc.getLevel());
        assertEquals("Nepal", bc.getCountry());
    }

    @Test
    @DisplayName("Four-argument constructor sets level to Beginner with scores")
    void testFourArgConstructor() {
        int[] scores = { 3, 4, 5, 2, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(2, name, "UK", scores);
        assertEquals("Beginner", bc.getLevel());
        assertArrayEquals(scores, bc.getScoreArray());
    }

    // ===== getOverallScore Tests (Beginner: simple average) =====

    @Test
    @DisplayName("getOverallScore calculates simple average")
    void testGetOverallScore() {
        int[] scores = { 2, 4, 3, 5, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        // (2+4+3+5+1) / 5 = 3.0
        assertEquals(3.0, bc.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with all same scores")
    void testGetOverallScoreAllSame() {
        int[] scores = { 4, 4, 4, 4, 4 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        assertEquals(4.0, bc.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for null scores")
    void testGetOverallScoreNull() {
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal");
        bc.setScores(null);
        assertEquals(0.0, bc.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for empty scores")
    void testGetOverallScoreEmpty() {
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal");
        bc.setScores(new int[0]);
        assertEquals(0.0, bc.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with perfect scores")
    void testGetOverallScorePerfect() {
        int[] scores = { 5, 5, 5, 5, 5 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        assertEquals(5.0, bc.getOverallScore(), 0.01);
    }

    // ===== getFullDetails Tests =====

    @Test
    @DisplayName("getFullDetails contains 'Beginner' level")
    void testGetFullDetailsContainsBeginner() {
        int[] scores = { 3, 4, 5, 2, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        String details = bc.getFullDetails();
        assertTrue(details.contains("Beginner"));
    }

    @Test
    @DisplayName("getFullDetails contains competitor number")
    void testGetFullDetailsContainsID() {
        int[] scores = { 3, 4, 5, 2, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        String details = bc.getFullDetails();
        assertTrue(details.contains("Competitor number 1"));
    }

    @Test
    @DisplayName("getFullDetails contains name and country")
    void testGetFullDetailsContainsNameAndCountry() {
        int[] scores = { 3, 4, 5, 2, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        String details = bc.getFullDetails();
        assertTrue(details.contains("Alice Smith"));
        assertTrue(details.contains("Nepal"));
    }

    // ===== Inheritance Tests =====

    @Test
    @DisplayName("BeginnerCompetitor is instance of Competitor")
    void testIsInstanceOfCompetitor() {
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal");
        assertTrue(bc instanceof Competitor);
    }

    @Test
    @DisplayName("getShortDetails from parent class works")
    void testGetShortDetailsInherited() {
        int[] scores = { 2, 4, 3, 5, 1 };
        BeginnerCompetitor bc = new BeginnerCompetitor(1, name, "Nepal", scores);
        String shortDetails = bc.getShortDetails();
        assertTrue(shortDetails.contains("CN 1"));
        assertTrue(shortDetails.contains("AS"));
        assertTrue(shortDetails.contains("3.0"));
    }
}
