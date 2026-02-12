package backend;

import java.util.Arrays;

/**
 * AdvancedCompetitor - Represents an advanced level competitor
 */
public class AdvancedCompetitor extends Competitor {

    public AdvancedCompetitor(int competitorID, Name competitorName, String country) {
        super(competitorID, competitorName, "Expert", country);
    }

    public AdvancedCompetitor(int competitorID, Name competitorName, String country, int[] scores) {
        super(competitorID, competitorName, "Expert", country, scores);
    }

    @Override
    public double getOverallScore() {
        int[] scores = getScoreArray();
        if (scores == null || scores.length < 3)
            return 0.0;

        // For advanced: average of top 3 scores
        int[] sortedScores = scores.clone();
        Arrays.sort(sortedScores);

        int sum = 0;
        int count = Math.min(3, sortedScores.length);
        for (int i = sortedScores.length - count; i < sortedScores.length; i++) {
            sum += sortedScores[i];
        }
        return (double) sum / count;
    }

    @Override
    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Competitor number ").append(getCompetitorID());
        sb.append(", name ").append(getCompetitorName().getFullName());
        sb.append(", country ").append(getCountry()).append(".\n");
        sb.append(getCompetitorName().getFirstName()).append(" is an Expert");
        sb.append(" and has an overall score of ").append(String.format("%.1f", getOverallScore()));
        return sb.toString();
    }
}