package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the IntermediateCompetitor class
 */
@DisplayName("IntermediateCompetitor Class Tests")
public class IntermediateCompetitorTest {

    private Name name;

    @BeforeEach
    void setUp() {
        name = new Name("Bob", "Johnson");
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Three-argument constructor sets level to Intermediate")
    void testThreeArgConstructor() {
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA");
        assertEquals(1, ic.getCompetitorID());
        assertEquals("Intermediate", ic.getLevel());
        assertEquals("USA", ic.getCountry());
    }

    @Test
    @DisplayName("Four-argument constructor sets level to Intermediate with scores")
    void testFourArgConstructor() {
        int[] scores = { 1, 2, 3, 4, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(2, name, "USA", scores);
        assertEquals("Intermediate", ic.getLevel());
        assertArrayEquals(scores, ic.getScoreArray());
    }

    // ===== getOverallScore Tests (Intermediate: average excluding highest and
    // lowest) =====

    @Test
    @DisplayName("getOverallScore excludes highest and lowest scores")
    void testGetOverallScore() {
        int[] scores = { 1, 2, 3, 4, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // Sorted: [1, 2, 3, 4, 5] -> exclude 1 and 5 -> avg(2,3,4) = 3.0
        assertEquals(3.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with all same scores")
    void testGetOverallScoreAllSame() {
        int[] scores = { 3, 3, 3, 3, 3 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // All same, trimmed mean is still 3.0
        assertEquals(3.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with varied scores")
    void testGetOverallScoreVaried() {
        int[] scores = { 1, 5, 3, 2, 4 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // Sorted: [1, 2, 3, 4, 5] -> exclude 1 and 5 -> avg(2,3,4) = 3.0
        assertEquals(3.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for null scores")
    void testGetOverallScoreNull() {
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA");
        ic.setScores(null);
        assertEquals(0.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for scores with 2 or fewer elements")
    void testGetOverallScoreTooFewScores() {
        int[] scores = { 3, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // Length <= 2 returns 0
        assertEquals(0.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with 3 scores excludes min and max")
    void testGetOverallScoreThreeScores() {
        int[] scores = { 1, 3, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // Sorted: [1, 3, 5] -> exclude 1 and 5 -> avg(3) = 3.0
        assertEquals(3.0, ic.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with high variance scores")
    void testGetOverallScoreHighVariance() {
        int[] scores = { 0, 0, 5, 5, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        // Sorted: [0, 0, 5, 5, 5] -> exclude 0 and 5 -> avg(0, 5, 5) = 10/3 ≈ 3.33
        assertEquals(10.0 / 3.0, ic.getOverallScore(), 0.01);
    }

    // ===== getFullDetails Tests =====

    @Test
    @DisplayName("getFullDetails contains 'Intermediate' level")
    void testGetFullDetailsContainsIntermediate() {
        int[] scores = { 1, 2, 3, 4, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        String details = ic.getFullDetails();
        assertTrue(details.contains("Intermediate"));
    }

    @Test
    @DisplayName("getFullDetails contains competitor info")
    void testGetFullDetailsContainsInfo() {
        int[] scores = { 1, 2, 3, 4, 5 };
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA", scores);
        String details = ic.getFullDetails();
        assertTrue(details.contains("Competitor number 1"));
        assertTrue(details.contains("Bob Johnson"));
        assertTrue(details.contains("USA"));
    }

    // ===== Inheritance Tests =====

    @Test
    @DisplayName("IntermediateCompetitor is instance of Competitor")
    void testIsInstanceOfCompetitor() {
        IntermediateCompetitor ic = new IntermediateCompetitor(1, name, "USA");
        assertTrue(ic instanceof Competitor);
    }
}
