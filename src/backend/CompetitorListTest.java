package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the CompetitorList class
 * Note: Tests for loadFromDatabase() are excluded as they require a live
 * database connection.
 */
@DisplayName("CompetitorList Class Tests")
public class CompetitorListTest {

    private CompetitorList competitorList;
    private Competitor competitor1;
    private Competitor competitor2;
    private Competitor competitor3;

    @BeforeEach
    void setUp() {
        competitorList = new CompetitorList();

        competitor1 = new Competitor(1, new Name("John", "Doe"), "Beginner", "Nepal",
                new int[] { 3, 4, 5, 2, 1 });
        competitor2 = new Competitor(2, new Name("Jane", "Smith"), "Intermediate", "UK",
                new int[] { 5, 5, 5, 5, 5 });
        competitor3 = new Competitor(3, new Name("Bob", "Brown"), "Expert", "USA",
                new int[] { 1, 1, 1, 1, 1 });
    }

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Constructor creates empty competitor list")
    void testConstructor() {
        assertEquals(0, competitorList.getCompetitorCount());
        assertNotNull(competitorList.getAllCompetitors());
        assertTrue(competitorList.getAllCompetitors().isEmpty());
    }

    // ===== addCompetitor Tests =====

    @Test
    @DisplayName("addCompetitor increases count")
    void testAddCompetitor() {
        competitorList.addCompetitor(competitor1);
        assertEquals(1, competitorList.getCompetitorCount());
    }

    @Test
    @DisplayName("addCompetitor adds multiple competitors")
    void testAddMultipleCompetitors() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        competitorList.addCompetitor(competitor3);
        assertEquals(3, competitorList.getCompetitorCount());
    }

    // ===== findCompetitor Tests =====

    @Test
    @DisplayName("findCompetitor returns correct competitor by ID")
    void testFindCompetitorExists() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        Competitor found = competitorList.findCompetitor(2);
        assertNotNull(found);
        assertEquals("Jane Smith", found.getCompetitorName().getFullName());
    }

    @Test
    @DisplayName("findCompetitor returns null for non-existent ID")
    void testFindCompetitorNotFound() {
        competitorList.addCompetitor(competitor1);
        assertNull(competitorList.findCompetitor(999));
    }

    @Test
    @DisplayName("findCompetitor on empty list returns null")
    void testFindCompetitorEmptyList() {
        assertNull(competitorList.findCompetitor(1));
    }

    // ===== getTopCompetitor Tests =====

    @Test
    @DisplayName("getTopCompetitor returns competitor with highest overall score")
    void testGetTopCompetitor() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        competitorList.addCompetitor(competitor3);
        Competitor top = competitorList.getTopCompetitor();
        assertNotNull(top);
        // competitor2 has all 5s -> overall = 5.0 (highest)
        assertEquals(2, top.getCompetitorID());
    }

    @Test
    @DisplayName("getTopCompetitor with single competitor returns that competitor")
    void testGetTopCompetitorSingle() {
        competitorList.addCompetitor(competitor1);
        Competitor top = competitorList.getTopCompetitor();
        assertNotNull(top);
        assertEquals(1, top.getCompetitorID());
    }

    @Test
    @DisplayName("getTopCompetitor on empty list returns null")
    void testGetTopCompetitorEmpty() {
        assertNull(competitorList.getTopCompetitor());
    }

    // ===== getScoreFrequency Tests =====

    @Test
    @DisplayName("getScoreFrequency counts individual scores correctly")
    void testGetScoreFrequency() {
        competitorList.addCompetitor(competitor1);
        Map<Integer, Integer> freq = competitorList.getScoreFrequency();
        // competitor1 scores: {3, 4, 5, 2, 1} -> each appears once
        assertEquals(1, freq.get(1));
        assertEquals(1, freq.get(2));
        assertEquals(1, freq.get(3));
        assertEquals(1, freq.get(4));
        assertEquals(1, freq.get(5));
    }

    @Test
    @DisplayName("getScoreFrequency accumulates across competitors")
    void testGetScoreFrequencyMultiple() {
        competitorList.addCompetitor(competitor2); // all 5s
        competitorList.addCompetitor(competitor3); // all 1s
        Map<Integer, Integer> freq = competitorList.getScoreFrequency();
        assertEquals(5, freq.get(5)); // five 5s from competitor2
        assertEquals(5, freq.get(1)); // five 1s from competitor3
    }

    @Test
    @DisplayName("getScoreFrequency returns empty map for empty list")
    void testGetScoreFrequencyEmpty() {
        Map<Integer, Integer> freq = competitorList.getScoreFrequency();
        assertTrue(freq.isEmpty());
    }

    // ===== generateReport Tests =====

    @Test
    @DisplayName("generateReport contains header")
    void testGenerateReportHeader() {
        competitorList.addCompetitor(competitor1);
        String report = competitorList.generateReport();
        assertTrue(report.contains("=== COMPETITOR REPORT ==="));
    }

    @Test
    @DisplayName("generateReport contains competitor data")
    void testGenerateReportContainsData() {
        competitorList.addCompetitor(competitor1);
        String report = competitorList.generateReport();
        assertTrue(report.contains("John Doe"));
        assertTrue(report.contains("Beginner"));
    }

    @Test
    @DisplayName("generateReport contains top performer section")
    void testGenerateReportTopPerformer() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        String report = competitorList.generateReport();
        assertTrue(report.contains("=== TOP PERFORMER ==="));
    }

    @Test
    @DisplayName("generateReport contains statistics section")
    void testGenerateReportStatistics() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        String report = competitorList.generateReport();
        assertTrue(report.contains("=== STATISTICS ==="));
        assertTrue(report.contains("Total competitors: 2"));
    }

    @Test
    @DisplayName("generateReport contains score frequency section")
    void testGenerateReportScoreFrequency() {
        competitorList.addCompetitor(competitor1);
        String report = competitorList.generateReport();
        assertTrue(report.contains("Score Frequency:"));
    }

    // ===== getCompetitorCount Tests =====

    @Test
    @DisplayName("getCompetitorCount returns 0 for empty list")
    void testGetCompetitorCountEmpty() {
        assertEquals(0, competitorList.getCompetitorCount());
    }

    @Test
    @DisplayName("getCompetitorCount returns correct count")
    void testGetCompetitorCount() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        assertEquals(2, competitorList.getCompetitorCount());
    }

    // ===== getAllCompetitors Tests =====

    @Test
    @DisplayName("getAllCompetitors returns all added competitors")
    void testGetAllCompetitors() {
        competitorList.addCompetitor(competitor1);
        competitorList.addCompetitor(competitor2);
        assertEquals(2, competitorList.getAllCompetitors().size());
        assertTrue(competitorList.getAllCompetitors().contains(competitor1));
        assertTrue(competitorList.getAllCompetitors().contains(competitor2));
    }
}
