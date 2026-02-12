package backend;

import java.util.Arrays;

/**
 * IntermediateCompetitor - Represents an intermediate level competitor
 */
public class IntermediateCompetitor extends Competitor {
    
    public IntermediateCompetitor(int competitorID, Name competitorName, String country) {
        super(competitorID, competitorName, "Intermediate", country);
    }

    public IntermediateCompetitor(int competitorID, Name competitorName, String country, int[] scores) {
        super(competitorID, competitorName, "Intermediate", country, scores);
    }

    @Override
    public double getOverallScore() {
        int[] scores = getScoreArray();
        if (scores == null || scores.length <= 2) return 0.0;
        
        // For intermediate: average excluding highest and lowest
        int[] sortedScores = scores.clone();
        Arrays.sort(sortedScores);
        
        int sum = 0;
        for (int i = 1; i < sortedScores.length - 1; i++) {
            sum += sortedScores[i];
        }
        return (double) sum / (sortedScores.length - 2);
    }

    @Override
    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Competitor number ").append(getCompetitorID());
        sb.append(", name ").append(getCompetitorName().getFullName());
        sb.append(", country ").append(getCountry()).append(".\n");
        sb.append(getCompetitorName().getFirstName()).append(" is an Intermediate");
        sb.append(" and has an overall score of ").append(String.format("%.1f", getOverallScore()));
        return sb.toString();
    }
}