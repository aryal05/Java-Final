package backend;

/**
 * BeginnerCompetitor - Represents a beginner level competitor
 */
public class BeginnerCompetitor extends Competitor {
    
    public BeginnerCompetitor(int competitorID, Name competitorName, String country) {
        super(competitorID, competitorName, "Beginner", country);
    }

    public BeginnerCompetitor(int competitorID, Name competitorName, String country, int[] scores) {
        super(competitorID, competitorName, "Beginner", country, scores);
    }

    @Override
    public double getOverallScore() {
        int[] scores = getScoreArray();
        if (scores == null || scores.length == 0) return 0.0;
        
        // For beginners: average of all scores
        int sum = 0;
        for (int score : scores) {
            sum += score;
        }
        return (double) sum / scores.length;
    }

    @Override
    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Competitor number ").append(getCompetitorID());
        sb.append(", name ").append(getCompetitorName().getFullName());
        sb.append(", country ").append(getCountry()).append(".\n");
        sb.append(getCompetitorName().getFirstName()).append(" is a Beginner");
        sb.append(" and has an overall score of ").append(String.format("%.1f", getOverallScore()));
        return sb.toString();
    }
}