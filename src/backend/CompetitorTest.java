package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Competitor class
 */
@DisplayName("Competitor Class Tests")
public class CompetitorTest {

    private Name name;
    private Competitor competitor;

    @BeforeEach
    void setUp() {
        name = new Name("John", "Doe");
        competitor = new Competitor(101, name, "Beginner", "Nepal");
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Four-argument constructor initializes fields and empty scores")
    void testFourArgConstructor() {
        assertEquals(101, competitor.getCompetitorID());
        assertEquals("John", competitor.getCompetitorName().getFirstName());
        assertEquals("Doe", competitor.getCompetitorName().getLastName());
        assertEquals("Beginner", competitor.getLevel());
        assertEquals("Nepal", competitor.getCountry());
        assertNotNull(competitor.getScoreArray());
        assertEquals(5, competitor.getScoreArray().length);
        // Default scores should be 0
        for (int score : competitor.getScoreArray()) {
            assertEquals(0, score);
        }
    }

    @Test
    @DisplayName("Five-argument constructor initializes fields with provided scores")
    void testFiveArgConstructor() {
        int[] scores = { 3, 4, 5, 2, 1 };
        Competitor c = new Competitor(102, name, "Intermediate", "UK", scores);
        assertEquals(102, c.getCompetitorID());
        assertEquals("Intermediate", c.getLevel());
        assertEquals("UK", c.getCountry());
        assertArrayEquals(scores, c.getScoreArray());
    }

    // ===== Getter Tests =====

    @Test
    @DisplayName("getCompetitorID returns correct ID")
    void testGetCompetitorID() {
        assertEquals(101, competitor.getCompetitorID());
    }

    @Test
    @DisplayName("getCompetitorName returns Name object")
    void testGetCompetitorName() {
        assertNotNull(competitor.getCompetitorName());
        assertEquals("John Doe", competitor.getCompetitorName().getFullName());
    }

    @Test
    @DisplayName("getLevel returns correct level")
    void testGetLevel() {
        assertEquals("Beginner", competitor.getLevel());
    }

    @Test
    @DisplayName("getCountry returns correct country")
    void testGetCountry() {
        assertEquals("Nepal", competitor.getCountry());
    }

    // ===== Setter Tests =====

    @Test
    @DisplayName("setCompetitorID updates ID")
    void testSetCompetitorID() {
        competitor.setCompetitorID(999);
        assertEquals(999, competitor.getCompetitorID());
    }

    @Test
    @DisplayName("setCompetitorName updates name")
    void testSetCompetitorName() {
        Name newName = new Name("Jane", "Smith");
        competitor.setCompetitorName(newName);
        assertEquals("Jane Smith", competitor.getCompetitorName().getFullName());
    }

    @Test
    @DisplayName("setLevel updates level")
    void testSetLevel() {
        competitor.setLevel("Expert");
        assertEquals("Expert", competitor.getLevel());
    }

    @Test
    @DisplayName("setCountry updates country")
    void testSetCountry() {
        competitor.setCountry("USA");
        assertEquals("USA", competitor.getCountry());
    }

    @Test
    @DisplayName("setScores updates scores array")
    void testSetScores() {
        int[] newScores = { 5, 5, 5, 5, 5 };
        competitor.setScores(newScores);
        assertArrayEquals(newScores, competitor.getScoreArray());
    }

    // ===== getOverallScore Tests =====

    @Test
    @DisplayName("getOverallScore calculates average correctly")
    void testGetOverallScore() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        // (3+4+5+2+1) / 5 = 3.0
        assertEquals(3.0, competitor.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for all-zero scores")
    void testGetOverallScoreAllZeros() {
        // Default scores are all 0
        assertEquals(0.0, competitor.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for null scores")
    void testGetOverallScoreNullScores() {
        competitor.setScores(null);
        assertEquals(0.0, competitor.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore returns 0 for empty scores array")
    void testGetOverallScoreEmptyScores() {
        competitor.setScores(new int[0]);
        assertEquals(0.0, competitor.getOverallScore(), 0.01);
    }

    @Test
    @DisplayName("getOverallScore with perfect scores")
    void testGetOverallScorePerfect() {
        int[] scores = { 5, 5, 5, 5, 5 };
        competitor.setScores(scores);
        assertEquals(5.0, competitor.getOverallScore(), 0.01);
    }

    // ===== getFullDetails Tests =====

    @Test
    @DisplayName("getFullDetails contains competitor number")
    void testGetFullDetailsContainsID() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String details = competitor.getFullDetails();
        assertTrue(details.contains("Competitor number 101"));
    }

    @Test
    @DisplayName("getFullDetails contains full name")
    void testGetFullDetailsContainsName() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String details = competitor.getFullDetails();
        assertTrue(details.contains("John Doe"));
    }

    @Test
    @DisplayName("getFullDetails contains country")
    void testGetFullDetailsContainsCountry() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String details = competitor.getFullDetails();
        assertTrue(details.contains("Nepal"));
    }

    @Test
    @DisplayName("getFullDetails contains level")
    void testGetFullDetailsContainsLevel() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String details = competitor.getFullDetails();
        assertTrue(details.contains("Beginner"));
    }

    @Test
    @DisplayName("getFullDetails contains overall score")
    void testGetFullDetailsContainsOverallScore() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String details = competitor.getFullDetails();
        assertTrue(details.contains("3.0"));
    }

    // ===== getShortDetails Tests =====

    @Test
    @DisplayName("getShortDetails returns correct format")
    void testGetShortDetails() {
        int[] scores = { 3, 4, 5, 2, 1 };
        competitor.setScores(scores);
        String shortDetails = competitor.getShortDetails();
        assertEquals("CN 101 (JD) has overall score 3.0.", shortDetails);
    }

    @Test
    @DisplayName("getShortDetails with zero scores")
    void testGetShortDetailsZeroScores() {
        String shortDetails = competitor.getShortDetails();
        assertEquals("CN 101 (JD) has overall score 0.0.", shortDetails);
    }
}
