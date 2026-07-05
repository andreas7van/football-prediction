package com.example.footballprediction.logic;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.footballprediction.data.DatabaseHelper;
import com.example.footballprediction.model.PredictionResult;

/**
 * Class responsible for calculating 1-X-2 probabilities
 * (home win / draw / away win) based on historical match results
 * stored in the local SQLite database.
 *
 * The engine uses:
 * - home performance of the home team
 * - away performance of the away team
 * - overall league tendencies (home/draw/away rates)
 *
 * and combines them with weighted averages.
 */
public class PredictionEngine {

    // Helper used to access the matches table from the database.
    private final DatabaseHelper dbHelper;

    public PredictionEngine(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Calculates probabilities for the match: homeTeamId vs awayTeamId.
     *
     * The method:
     * 1. Loads statistics of the home team at home.
     * 2. Loads statistics of the away team away.
     * 3. Loads global league statistics.
     * 4. Combines them with weighted scores for 1-X-2.
     *
     * @param homeTeamId ID of the home team
     * @param awayTeamId ID of the away team
     * @return PredictionResult containing probabilities (in %) and sample size
     */
    public PredictionResult predictMatch(int homeTeamId, int awayTeamId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Statistics of the home team playing at home.
        TeamStats homeHomeStats = getTeamHomeStats(db, homeTeamId);

        // Statistics of the away team playing away.
        TeamStats awayAwayStats = getTeamAwayStats(db, awayTeamId);

        // Global league statistics (all matches).
        LeagueStats leagueStats = getLeagueStats(db);

        // Total number of matches used for team statistics.
        int sampleSize = homeHomeStats.games + awayAwayStats.games;

        // If we have no data for teams or league, fall back to a neutral distribution.
        if (sampleSize == 0 || leagueStats.games == 0) {
            // Neutral default: 34 / 33 / 33 (home / draw / away)
            double homeProb = 34.0;
            double drawProb = 33.0;
            double awayProb = 33.0;
            return new PredictionResult(homeProb, drawProb, awayProb, sampleSize);
        }

        // ================= Team-based probabilities =================

        // Home team performance at home.
        double homeWinHome = homeHomeStats.games > 0
                ? (double) homeHomeStats.wins / homeHomeStats.games
                : leagueStats.homeWinRate();

        double drawHome = homeHomeStats.games > 0
                ? (double) homeHomeStats.draws / homeHomeStats.games
                : leagueStats.drawRate();

        double awayWinHome = homeHomeStats.games > 0
                ? (double) homeHomeStats.losses / homeHomeStats.games
                : leagueStats.awayWinRate();

        // Away team performance away from home.
        double awayWinAway = awayAwayStats.games > 0
                ? (double) awayAwayStats.wins / awayAwayStats.games
                : leagueStats.awayWinRate();

        double drawAway = awayAwayStats.games > 0
                ? (double) awayAwayStats.draws / awayAwayStats.games
                : leagueStats.drawRate();

        double homeWinAway = awayAwayStats.games > 0
                ? (double) awayAwayStats.losses / awayAwayStats.games
                : leagueStats.homeWinRate();

        // ================= League-based probabilities =================

        double leagueHome = leagueStats.homeWinRate();
        double leagueDraw = leagueStats.drawRate();
        double leagueAway = leagueStats.awayWinRate();

        // ================= Weighted scores for 1 - X - 2 =================
        //
        // Each outcome score is a combination of:
        // - home team stats at home
        // - away team stats away
        // - league-wide tendencies
        //
        // The weights (0.4 / 0.3 / 0.3) can be tuned for experimentation.

        double scoreHome =
                0.4 * homeWinHome +
                        0.3 * homeWinAway +
                        0.3 * leagueHome;

        double scoreDraw =
                0.4 * drawHome +
                        0.3 * drawAway +
                        0.3 * leagueDraw;

        double scoreAway =
                0.4 * awayWinAway +
                        0.3 * awayWinHome +
                        0.3 * leagueAway;

        double sum = scoreHome + scoreDraw + scoreAway;

        double homeProb;
        double drawProb;
        double awayProb;

        // Convert scores into percentage probabilities.
        if (sum <= 0) {
            // Fallback again to a neutral distribution if something went wrong.
            homeProb = 34.0;
            drawProb = 33.0;
            awayProb = 33.0;
        } else {
            homeProb = scoreHome / sum * 100.0;
            drawProb = scoreDraw / sum * 100.0;
            awayProb = scoreAway / sum * 100.0;
        }

        return new PredictionResult(homeProb, drawProb, awayProb, sampleSize);
    }

    // ================== Helper methods ==================

    /**
     * Returns statistics for a team when playing at home.
     *
     * It counts:
     * - games
     * - wins
     * - draws
     * - losses
     *
     * Only matches with valid scores (both goals >= 0) are considered.
     */
    private TeamStats getTeamHomeStats(SQLiteDatabase db, int teamId) {
        TeamStats stats = new TeamStats();

        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_MATCHES,
                    new String[]{
                            DatabaseHelper.COL_MATCH_HOME_GOALS,
                            DatabaseHelper.COL_MATCH_AWAY_GOALS
                    },
                    DatabaseHelper.COL_MATCH_HOME_TEAM_ID + " = ?",
                    new String[]{String.valueOf(teamId)},
                    null,
                    null,
                    null
            );

            if (cursor != null) {
                int idxHome = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_HOME_GOALS);
                int idxAway = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_AWAY_GOALS);

                while (cursor.moveToNext()) {
                    int homeGoals = cursor.getInt(idxHome);
                    int awayGoals = cursor.getInt(idxAway);

                    // Ignore matches with placeholder or invalid scores.
                    if (homeGoals < 0 || awayGoals < 0) continue;

                    stats.games++;
                    if (homeGoals > awayGoals) {
                        stats.wins++;
                    } else if (homeGoals == awayGoals) {
                        stats.draws++;
                    } else {
                        stats.losses++;
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        return stats;
    }

    /**
     * Returns statistics for a team when playing away.
     *
     * Similar to getTeamHomeStats but from the perspective
     * of the away team.
     */
    private TeamStats getTeamAwayStats(SQLiteDatabase db, int teamId) {
        TeamStats stats = new TeamStats();

        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_MATCHES,
                    new String[]{
                            DatabaseHelper.COL_MATCH_HOME_GOALS,
                            DatabaseHelper.COL_MATCH_AWAY_GOALS
                    },
                    DatabaseHelper.COL_MATCH_AWAY_TEAM_ID + " = ?",
                    new String[]{String.valueOf(teamId)},
                    null,
                    null,
                    null
            );

            if (cursor != null) {
                int idxHome = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_HOME_GOALS);
                int idxAway = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_AWAY_GOALS);

                while (cursor.moveToNext()) {
                    int homeGoals = cursor.getInt(idxHome);
                    int awayGoals = cursor.getInt(idxAway);

                    // Ignore matches with placeholder or invalid scores.
                    if (homeGoals < 0 || awayGoals < 0) continue;

                    stats.games++;
                    if (awayGoals > homeGoals) {
                        stats.wins++;
                    } else if (awayGoals == homeGoals) {
                        stats.draws++;
                    } else {
                        stats.losses++;
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        return stats;
    }

    /**
     * Calculates global league statistics (for all matches).
     *
     * Counts:
     * - total games
     * - home wins
     * - draws
     * - away wins
     *
     * and provides rates via helper methods (homeWinRate, drawRate, awayWinRate).
     */
    private LeagueStats getLeagueStats(SQLiteDatabase db) {
        LeagueStats stats = new LeagueStats();

        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_MATCHES,
                    new String[]{
                            DatabaseHelper.COL_MATCH_HOME_GOALS,
                            DatabaseHelper.COL_MATCH_AWAY_GOALS
                    },
                    null,
                    null,
                    null,
                    null,
                    null
            );

            if (cursor != null) {
                int idxHome = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_HOME_GOALS);
                int idxAway = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_AWAY_GOALS);

                while (cursor.moveToNext()) {
                    int homeGoals = cursor.getInt(idxHome);
                    int awayGoals = cursor.getInt(idxAway);

                    // Ignore matches with placeholder or invalid scores.
                    if (homeGoals < 0 || awayGoals < 0) continue;

                    stats.games++;
                    if (homeGoals > awayGoals) {
                        stats.homeWins++;
                    } else if (homeGoals == awayGoals) {
                        stats.draws++;
                    } else {
                        stats.awayWins++;
                    }
                }
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        return stats;
    }

    // ================== Inner helper classes ==================

    /**
     * Simple structure that holds basic statistics for a team:
     * number of games, wins, draws and losses.
     */
    private static class TeamStats {
        int games = 0;
        int wins = 0;
        int draws = 0;
        int losses = 0;
    }

    /**
     * Simple structure that holds global league statistics:
     * total games, home wins, draws, and away wins, and provides
     * methods to compute the corresponding rates.
     */
    private static class LeagueStats {
        int games = 0;
        int homeWins = 0;
        int draws = 0;
        int awayWins = 0;

        double homeWinRate() {
            return games > 0 ? (double) homeWins / games : 0.0;
        }

        double drawRate() {
            return games > 0 ? (double) draws / games : 0.0;
        }

        double awayWinRate() {
            return games > 0 ? (double) awayWins / games : 0.0;
        }
    }
}
