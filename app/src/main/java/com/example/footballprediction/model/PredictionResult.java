package com.example.footballprediction.model;

/**
 * Holds the result of a prediction for a football match.
 *
 * It contains:
 * - the probabilities for:
 *      * home win (1)
 *      * draw (X)
 *      * away win (2)
 * - the sample size (number of past matches used
 *   to calculate these probabilities)
 */
public class PredictionResult {

    // Probability (0–100) that the home team will win.
    private final double homeWinProbability;

    // Probability (0–100) that the match will end in a draw.
    private final double drawProbability;

    // Probability (0–100) that the away team will win.
    private final double awayWinProbability;

    /**
     * Number of matches used as a statistical sample
     * in order to compute the above probabilities.
     * (e.g. number of head-to-head or recent matches)
     */
    private final int sampleSize;

    /**
     * Creates a new PredictionResult with the given probabilities
     * and the corresponding sample size.
     *
     * @param homeWinProbability probability of home win (1)
     * @param drawProbability    probability of draw (X)
     * @param awayWinProbability probability of away win (2)
     * @param sampleSize         number of matches used for the statistics
     */
    public PredictionResult(double homeWinProbability,
                            double drawProbability,
                            double awayWinProbability,
                            int sampleSize) {
        this.homeWinProbability = homeWinProbability;
        this.drawProbability = drawProbability;
        this.awayWinProbability = awayWinProbability;
        this.sampleSize = sampleSize;
    }

    public double getHomeWinProbability() {
        return homeWinProbability;
    }

    public double getDrawProbability() {
        return drawProbability;
    }

    public double getAwayWinProbability() {
        return awayWinProbability;
    }

    public int getSampleSize() {
        return sampleSize;
    }

    /**
     * Returns a short human-readable description of the most likely outcome
     * based on the three probability values (home / draw / away).
     *
     * This is used directly in the UI, e.g. in MatchDetailActivity.
     */
    public String getMostLikelyOutcomeDescription() {
        if (homeWinProbability >= drawProbability && homeWinProbability >= awayWinProbability) {
            return "Πιθανότερο αποτέλεσμα: Νίκη γηπεδούχου";
        } else if (awayWinProbability >= homeWinProbability && awayWinProbability >= drawProbability) {
            return "Πιθανότερο αποτέλεσμα: Νίκη φιλοξενούμενου";
        } else {
            return "Πιθανότερο αποτέλεσμα: Ισοπαλία";
        }
    }
}
