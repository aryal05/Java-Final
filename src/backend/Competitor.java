package backend;

/**
 * Competitor class for managing competition participants
 * Based on 5CS019 Assignment requirements
 */
public class Competitor {
    private int competitorID;
    private Name competitorName;
    private String level;
    private String country;
    private int[] scores;

    public Competitor(int competitorID, Name competitorName, String level, String country) {
        this.competitorID = competitorID;
        this.competitorName = competitorName;
        this.level = level;
        this.country = country;
        this.scores = new int[5];
    }

    public Competitor(int competitorID, Name competitorName, String level, String country, int[] scores) {
        this.competitorID = competitorID;
        this.competitorName = competitorName;
        this.level = level;
        this.country = country;
        this.scores = scores;
    }

    public int getCompetitorID() { return competitorID; }
    public Name getCompetitorName() { return competitorName; }
    public String getLevel() { return level; }
    public String getCountry() { return country; }
    public int[] getScoreArray() { return scores; }

    public void setCompetitorID(int competitorID) { this.competitorID = competitorID; }
    public void setCompetitorName(Name competitorName) { this.competitorName = competitorName; }
    public void setLevel(String level) { this.level = level; }
    public void setCountry(String country) { this.country = country; }
    public void setScores(int[] scores) { this.scores = scores; }

    public double getOverallScore() {
        if (scores == null || scores.length == 0) return 0.0;
        
        int sum = 0;
        for (int score : scores) {
            sum += score;
        }
        return (double) sum / scores.length;
    }

    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Competitor number ").append(competitorID);
        sb.append(", name ").append(competitorName.getFullName());
        sb.append(", country ").append(country).append(".\n");
        sb.append(competitorName.getFirstName()).append(" is a ").append(level);
        sb.append(" and has an overall score of ").append(String.format("%.1f", getOverallScore()));
        return sb.toString();
    }

    public String getShortDetails() {
        return String.format("CN %d (%s) has overall score %.1f.", 
            competitorID, competitorName.getInitials(), getOverallScore());
    }
}