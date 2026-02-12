package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the AdvancedCompetitor class
 */
@DisplayName("AdvancedCompetitor Class Tests")
public class AdvancedCompetitorTest {

    private Name name;

    @BeforeEach
    void setUp() {
        name = new Name("Charlie", "Brown");
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Three-argument constructor sets level to Expert")
    void testThreeArgConstructor() {
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India");
        assertEquals(1, ac.getCompetitorID());
        assertEquals("Expert", ac.getLevel());
        assertEquals("India", ac.getCountry());
    }

    @Test
    @DisplayName("Four-argument constructor sets level to Expert with scores")
    void testFourArgConstructor() {
        int[] scores = { 1, 2, 3, 4, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(2, name, "India", scores);
        assertEquals("Expert", ac.getLevel());
        assertArrayEquals(scores, ac.getScoreArray());
    }

    // ===== getOverallScore Tests (Advanced: average of top 3 scores) =====

    @Test
    @DisplayName("getOverallScore calculates average of top 3 scores")
    void testGetOverallScore() {
        int[] scores = { 1, 2, 3, 4, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        // Top 3: 5, 4, 3 -> avg = (5+4+3)/3 = 4.0
        assertEquals(4.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with all same scores")
    void testGetOverallScoreAllSame() {
        int[] scores = { 3, 3, 3, 3, 3 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        assertEquals(3.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with perfect scores")
    void testGetOverallScorePerfect() {
        int[] scores = { 5, 5, 5, 5, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        assertEquals(5.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with exactly 3 scores")
    void testGetOverallScoreExactlyThree() {
        int[] scores = { 2, 4, 3 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        // All 3 are the "top 3": avg = (2+3+4)/3 = 3.0
        assertEquals(3.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for fewer than 3 scores")
    void testGetOverallScoreTooFewScores() {
        int[] scores = { 3, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        assertEquals(0.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for null scores")
    void testGetOverallScoreNull() {
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India");
        ac.setScores(null);
        assertEquals(0.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with unsorted scores picks top 3")
    void testGetOverallScoreUnsorted() {
        int[] scores = { 5, 1, 4, 2, 3 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        // Top 3: 5, 4, 3 -> avg = 4.0
        assertEquals(4.0, ac.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with zeros and one high score")
    void testGetOverallScoreWithZeros() {
        int[] scores = { 0, 0, 0, 0, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        // Top 3: 5, 0, 0 -> avg = 5/3 ≈ 1.67
        assertEquals(5.0 / 3.0, ac.getOverallScore(), 0.01);
    }

    // ===== getFullDetails Tests =====

    @Test
    @DisplayName("getFullDetails contains 'Expert' level")
    void testGetFullDetailsContainsExpert() {
        int[] scores = { 1, 2, 3, 4, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        String details = ac.getFullDetails();
        assertTrue(details.contains("Expert"));
    }

    @Test
    @DisplayName("getFullDetails contains competitor info")
    void testGetFullDetailsContainsInfo() {
        int[] scores = { 1, 2, 3, 4, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        String details = ac.getFullDetails();
        assertTrue(details.contains("Competitor number 1"));
        assertTrue(details.contains("Charlie Brown"));
        assertTrue(details.contains("India"));
    }

    @Test
    @DisplayName("getFullDetails contains correct overall score")
    void testGetFullDetailsOverallScore() {
        int[] scores = { 1, 2, 3, 4, 5 };
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India", scores);
        String details = ac.getFullDetails();
        assertTrue(details.contains("4.0"));
    }

    // ===== Inheritance Tests =====

    @Test
    @DisplayName("AdvancedCompetitor is instance of Competitor")
    void testIsInstanceOfCompetitor() {
        AdvancedCompetitor ac = new AdvancedCompetitor(1, name, "India");
        assertTrue(ac instanceof Competitor);
    }
}
