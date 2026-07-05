package com.example.footballprediction.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.footballprediction.model.Match;
import com.example.footballprediction.model.Team;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for accessing the local SQLite database.
 *
 * It works with the pre-populated database file "football_prediction.db"
 * which contains the following tables:
 *  - teams
 *  - matches
 *
 * This class provides:
 *  - table and column constants
 *  - creation / upgrade logic as a fallback
 *  - convenience methods for querying teams and matches.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Name of the SQLite database file.
    public static final String DATABASE_NAME = "football_prediction.db";

    // Database version (used for onUpgrade logic).
    public static final int DATABASE_VERSION = 1;

    // ---------------------- TEAMS TABLE ----------------------

    public static final String TABLE_TEAMS = "teams";
    public static final String COL_TEAM_ID = "id";
    public static final String COL_TEAM_NAME = "name";
    public static final String COL_TEAM_SHORT_NAME = "short_name";
    public static final String COL_TEAM_CODE = "code";
    public static final String COL_TEAM_LOGO_RES_NAME = "logo_res_name";

    // ---------------------- MATCHES TABLE ----------------------

    public static final String TABLE_MATCHES = "matches";
    public static final String COL_MATCH_ID = "id";
    public static final String COL_MATCH_SEASON = "season";
    public static final String COL_MATCH_MATCHDAY = "matchday";
    public static final String COL_MATCH_DATE = "date";
    public static final String COL_MATCH_HOME_TEAM_ID = "home_team_id";
    public static final String COL_MATCH_AWAY_TEAM_ID = "away_team_id";
    public static final String COL_MATCH_HOME_GOALS = "home_goals";
    public static final String COL_MATCH_AWAY_GOALS = "away_goals";

    /**
     * Constructor that initializes the SQLiteOpenHelper with the given context,
     * database name and version.
     */
    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * If you use a PRE-POPULATED database (football_prediction.db in assets),
     * this onCreate method will usually NOT be called, because the database
     * file is copied over by DatabaseCopier.
     *
     * It is kept here as a fallback, in case the database needs to be created
     * from scratch.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTeams = "CREATE TABLE IF NOT EXISTS " + TABLE_TEAMS + " (" +
                COL_TEAM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_TEAM_NAME + " TEXT NOT NULL," +
                COL_TEAM_SHORT_NAME + " TEXT," +
                COL_TEAM_CODE + " TEXT UNIQUE," +
                COL_TEAM_LOGO_RES_NAME + " TEXT" +
                ");";

        String createMatches = "CREATE TABLE IF NOT EXISTS " + TABLE_MATCHES + " (" +
                COL_MATCH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_MATCH_SEASON + " TEXT NOT NULL," +
                COL_MATCH_MATCHDAY + " INTEGER NOT NULL," +
                COL_MATCH_DATE + " TEXT NOT NULL," +
                COL_MATCH_HOME_TEAM_ID + " INTEGER NOT NULL," +
                COL_MATCH_AWAY_TEAM_ID + " INTEGER NOT NULL," +
                COL_MATCH_HOME_GOALS + " INTEGER NOT NULL," +
                COL_MATCH_AWAY_GOALS + " INTEGER NOT NULL," +
                "FOREIGN KEY(" + COL_MATCH_HOME_TEAM_ID + ") REFERENCES " + TABLE_TEAMS + "(" + COL_TEAM_ID + ")," +
                "FOREIGN KEY(" + COL_MATCH_AWAY_TEAM_ID + ") REFERENCES " + TABLE_TEAMS + "(" + COL_TEAM_ID + ")" +
                ");";

        db.execSQL(createTeams);
        db.execSQL(createMatches);
    }

    /**
     * Handles database schema upgrades.
     *
     * For the purposes of this project / thesis, a simple approach is used:
     * drop existing tables and recreate them. In a production app you would
     * normally implement proper migration logic here.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For the thesis, no complex migration strategy is required.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATCHES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TEAMS);
        onCreate(db);
    }

    // -------------------------------------------------------------------------
    //                               TEAMS
    // -------------------------------------------------------------------------

    /**
     * Returns a single Team object by its ID.
     *
     * @param teamId the unique ID of the team
     * @return Team instance or null if no team with this ID exists
     */
    public Team getTeamById(int teamId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        Team team = null;

        try {
            cursor = db.query(
                    TABLE_TEAMS,
                    null, // all columns
                    COL_TEAM_ID + " = ?",
                    new String[]{String.valueOf(teamId)},
                    null,
                    null,
                    null,
                    "1" // limit 1
            );

            if (cursor != null && cursor.moveToFirst()) {
                team = new Team();
                team.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TEAM_ID)));
                team.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_NAME)));
                team.setShortName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_SHORT_NAME)));
                team.setCode(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_CODE)));
                team.setLogoResName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_LOGO_RES_NAME)));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return team;
    }

    /**
     * Returns ALL teams, sorted alphabetically by name.
     *
     * This is mainly used to populate spinners and lists.
     */
    public List<Team> getAllTeams() {
        List<Team> teams = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(
                    TABLE_TEAMS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    COL_TEAM_NAME + " ASC"
            );

            while (cursor != null && cursor.moveToNext()) {
                Team team = new Team();
                team.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TEAM_ID)));
                team.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_NAME)));
                team.setShortName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_SHORT_NAME)));
                team.setCode(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_CODE)));
                team.setLogoResName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEAM_LOGO_RES_NAME)));
                teams.add(team);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return teams;
    }

    // -------------------------------------------------------------------------
    //                               MATCHES
    // -------------------------------------------------------------------------

    /**
     * Returns the last N matches of a team (both home and away),
     * sorted from the most recent to the oldest.
     *
     * @param teamId ID of the team
     * @param limit  maximum number of matches to return
     * @return list of Match objects
     */
    public List<Match> getLastMatchesForTeam(int teamId, int limit) {
        List<Match> matches = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;

        try {
            String selection =
                    "(" + COL_MATCH_HOME_TEAM_ID + " = ? OR " + COL_MATCH_AWAY_TEAM_ID + " = ?)";
            String[] selectionArgs = new String[]{
                    String.valueOf(teamId),
                    String.valueOf(teamId)
            };

            String orderBy = COL_MATCH_DATE + " DESC, " + COL_MATCH_ID + " DESC";
            String limitStr = String.valueOf(limit);

            cursor = db.query(
                    TABLE_MATCHES,
                    null,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    orderBy,
                    limitStr
            );

            while (cursor != null && cursor.moveToNext()) {
                Match match = buildMatchFromCursor(cursor);
                matches.add(match);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return matches;
    }

    /**
     * Returns all matches of a specific season and matchday (round).
     *
     * Used to display the fixtures for a given matchday.
     */
    public List<Match> getMatchesByMatchday(String season, int matchday) {
        List<Match> matches = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;

        try {
            String selection = COL_MATCH_SEASON + " = ? AND " + COL_MATCH_MATCHDAY + " = ?";
            String[] selectionArgs = new String[]{
                    season,
                    String.valueOf(matchday)
            };

            String orderBy = COL_MATCH_DATE + " ASC, " + COL_MATCH_ID + " ASC";

            cursor = db.query(
                    TABLE_MATCHES,
                    null,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    orderBy
            );

            while (cursor != null && cursor.moveToNext()) {
                Match match = buildMatchFromCursor(cursor);
                matches.add(match);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return matches;
    }

    /**
     * Returns ALL matches of a given team in a specific season
     * (both home and away).
     *
     * Used by:
     * - the team filter in MatchListActivity
     * - TeamDetailActivity for season statistics.
     */
    public List<Match> getMatchesBySeasonAndTeam(String season, int teamId) {
        List<Match> matches = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(
                    TABLE_MATCHES,
                    null,
                    COL_MATCH_SEASON + " = ? AND (" +
                            COL_MATCH_HOME_TEAM_ID + " = ? OR " +
                            COL_MATCH_AWAY_TEAM_ID + " = ?)",
                    new String[]{
                            season,
                            String.valueOf(teamId),
                            String.valueOf(teamId)
                    },
                    null,
                    null,
                    COL_MATCH_MATCHDAY + " ASC"
            );

            while (cursor != null && cursor.moveToNext()) {
                Match match = buildMatchFromCursor(cursor);
                matches.add(match);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return matches;
    }

    /**
     * Returns head-to-head statistics between two teams.
     *
     * It looks at ALL historical matches between the two teams
     * (no season filter) and returns an int[4] array:
     *
     *  [0] = total games
     *  [1] = wins of the "home" team as given in the parameters
     *  [2] = draws
     *  [3] = wins of the "away" team as given in the parameters
     */
    public int[] getHeadToHeadStats(int homeTeamId, int awayTeamId) {
        int total = 0;
        int homeWins = 0;
        int draws = 0;
        int awayWins = 0;

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(
                    TABLE_MATCHES,
                    new String[]{
                            COL_MATCH_HOME_TEAM_ID,
                            COL_MATCH_AWAY_TEAM_ID,
                            COL_MATCH_HOME_GOALS,
                            COL_MATCH_AWAY_GOALS
                    },
                    "(" + COL_MATCH_HOME_TEAM_ID + " = ? AND " + COL_MATCH_AWAY_TEAM_ID + " = ?) OR (" +
                            COL_MATCH_HOME_TEAM_ID + " = ? AND " + COL_MATCH_AWAY_TEAM_ID + " = ?)",
                    new String[]{
                            String.valueOf(homeTeamId),
                            String.valueOf(awayTeamId),
                            String.valueOf(awayTeamId),
                            String.valueOf(homeTeamId)
                    },
                    null,
                    null,
                    null
            );

            while (cursor != null && cursor.moveToNext()) {
                int dbHomeId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_HOME_TEAM_ID));
                int dbAwayId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_AWAY_TEAM_ID));
                int homeGoals = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_HOME_GOALS));
                int awayGoals = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_AWAY_GOALS));

                total++;

                if (homeGoals == awayGoals) {
                    draws++;
                } else {
                    // Determine winner based on goals, then map it to
                    // "home" or "away" from the method parameters.
                    int winnerTeamId = (homeGoals > awayGoals) ? dbHomeId : dbAwayId;

                    if (winnerTeamId == homeTeamId) {
                        homeWins++;
                    } else if (winnerTeamId == awayTeamId) {
                        awayWins++;
                    }
                }
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return new int[]{total, homeWins, draws, awayWins};
    }

    /**
     * Builds a Match object from the current row of the given cursor.
     *
     * This centralizes the mapping between database columns
     * and the Match model.
     */
    private Match buildMatchFromCursor(Cursor cursor) {
        Match match = new Match();

        match.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_ID)));
        match.setSeason(cursor.getString(cursor.getColumnIndexOrThrow(COL_MATCH_SEASON)));
        match.setMatchday(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_MATCHDAY)));
        match.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_MATCH_DATE)));
        match.setHomeTeamId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_HOME_TEAM_ID)));
        match.setAwayTeamId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_AWAY_TEAM_ID)));
        match.setHomeGoals(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_HOME_GOALS)));
        match.setAwayGoals(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MATCH_AWAY_GOALS)));

        return match;
    }
}
