package backend;

import database.DBFetch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * CompetitorList class manages a collection of competitors
 * Provides methods to generate reports and statistics
 */
public class CompetitorList {
    private ArrayList<Competitor> competitors;

    /**
     * Constructor initializes the competitor list
     */
    public CompetitorList() {
        this.competitors = new ArrayList<>();
    }

    /**
     * Adds a competitor to the list
     * @param competitor The competitor to add
     */
    public void addCompetitor(Competitor competitor) {
        competitors.add(competitor);
    }

    /**
     * Loads competitors from database
     */
    public void loadFromDatabase() {
        competitors = DBFetch.getAllCompetitors();
    }

    /**
     * Finds a competitor by ID
     * @param id The competitor ID to search for
     * @return The competitor if found, null otherwise
     */
    public Competitor findCompetitor(int id) {
        for (Competitor c : competitors) {
            if (c.getCompetitorID() == id) {
                return c;
            }
        }
        return null;
    }

    /**
     * Gets the competitor with the highest score
     * @return The top competitor
     */
    public Competitor getTopCompetitor() {
        if (competitors.isEmpty()) return null;
        
        Competitor top = competitors.get(0);
        for (Competitor c : competitors) {
            if (c.getOverallScore() > top.getOverallScore()) {
                top = c;
            }
        }
        return top;
    }

    /**
     * Calculates frequency of individual scores
     * @return Map of score to frequency
     */
    public Map<Integer, Integer> getScoreFrequency() {
        Map<Integer, Integer> frequency = new HashMap<>();
        
        for (Competitor c : competitors) {
            int[] scores = c.getScoreArray();
            for (int score : scores) {
                frequency.put(score, frequency.getOrDefault(score, 0) + 1);
            }
        }
        return frequency;
    }

    /**
     * Generates a full report of all competitors
     * @return String containing the complete report
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        
        // Competitor Table
        report.append("=== COMPETITOR REPORT ===\n\n");
        report.append(String.format("%-5s %-20s %-15s %-20s %-10s\n", 
            "ID", "Name", "Level", "Scores", "Overall"));
        report.append("-".repeat(80)).append("\n");
        
        for (Competitor c : competitors) {
            int[] scores = c.getScoreArray();
            StringBuilder scoreStr = new StringBuilder();
            for (int score : scores) {
                scoreStr.append(score).append(" ");
            }
            
            report.append(String.format("%-5d %-20s %-15s %-20s %.1f\n",
                c.getCompetitorID(),
                c.getCompetitorName().getFullName(),
                c.getLevel(),
                scoreStr.toString().trim(),
                c.getOverallScore()));
        }
        
        // Top Competitor
        report.append("\n=== TOP PERFORMER ===\n");
        Competitor top = getTopCompetitor();
        if (top != null) {
            report.append(top.getFullDetails()).append("\n");
        }
        
        // Statistics
        report.append("\n=== STATISTICS ===\n");
        report.append("Total competitors: ").append(competitors.size()).append("\n");
        
        // Score Frequency
        report.append("\nScore Frequency:\n");
        Map<Integer, Integer> freq = getScoreFrequency();
        report.append("Score:     ");
        for (int i = 1; i <= 5; i++) {
            report.append(String.format("%-3d ", i));
        }
        report.append("\nFrequency: ");
        for (int i = 1; i <= 5; i++) {
            report.append(String.format("%-3d ", freq.getOrDefault(i, 0)));
        }
        report.append("\n");
        
        return report.toString();
    }

    /**
     * Gets the total number of competitors
     * @return Number of competitors
     */
    public int getCompetitorCount() {
        return competitors.size();
    }

    /**
     * Gets all competitors
     * @return ArrayList of all competitors
     */
    public ArrayList<Competitor> getAllCompetitors() {
        return competitors;
    }
}