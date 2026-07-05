package com.example.footballprediction.ui;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;

import com.example.footballprediction.R;
import com.example.footballprediction.data.DatabaseHelper;
import com.example.footballprediction.logic.PredictionEngine;
import com.example.footballprediction.model.Match;
import com.example.footballprediction.model.PredictionResult;
import com.example.footballprediction.model.Team;

import java.util.Locale;

/**
 * Activity that displays detailed information about a specific match.
 * It shows:
 * - Team names and logos
 * - Match date
 * - Probabilities for home win / draw / away win
 * - Most likely outcome
 * - Head-to-head statistics between the two teams
 */
public class MatchDetailActivity extends AppCompatActivity {

    // UI elements for logos and team names
    private ImageView imageViewHomeLogo;
    private ImageView imageViewAwayLogo;
    private TextView textViewHomeTeamName;
    private TextView textViewAwayTeamName;

    // UI element for match date
    private TextView textViewDate;

    // UI elements for displaying probability values
    private TextView textViewHomeWin;
    private TextView textViewDraw;
    private TextView textViewAwayWin;
    private TextView textViewMostLikely;

    // ProgressBars for visualizing probabilities of 1-X-2
    private ProgressBar progressHomeWin;
    private ProgressBar progressDraw;
    private ProgressBar progressAwayWin;

    // UI elements for head-to-head statistics
    private TextView textViewHeadToHeadTotal;
    private TextView textViewHeadToHeadHomeWins;
    private TextView textViewHeadToHeadDraws;
    private TextView textViewHeadToHeadAwayWins;

    // Database helper for accessing local SQLite database
    private DatabaseHelper dbHelper;

    // Engine that calculates match outcome probabilities
    private PredictionEngine predictionEngine;

    // Model objects representing the current match and its teams
    private Match match;
    private Team homeTeam;
    private Team awayTeam;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_detail);

        // Initialize database helper and prediction engine.
        // The PredictionEngine uses the same DatabaseHelper to query historical data.
        dbHelper = new DatabaseHelper(this);
        predictionEngine = new PredictionEngine(dbHelper);

        // Bind all views from the layout.
        initViews();

        // Load match and team data based on the match ID passed from MatchListActivity.
        loadMatchAndTeams();

        // If all data is available, display it and calculate predictions.
        if (match != null && homeTeam != null && awayTeam != null) {
            displayMatchInfo();
            runPredictionAndDisplay();
            loadHeadToHeadStats();
        }
    }

    /**
     * Finds and assigns all view references from the XML layout.
     */
    private void initViews() {
        imageViewHomeLogo = findViewById(R.id.imageViewDetailHomeLogo);
        imageViewAwayLogo = findViewById(R.id.imageViewDetailAwayLogo);
        textViewHomeTeamName = findViewById(R.id.textViewDetailHomeTeam);
        textViewAwayTeamName = findViewById(R.id.textViewDetailAwayTeam);
        textViewDate = findViewById(R.id.textViewDetailDate);
        textViewHomeWin = findViewById(R.id.textViewHomeWinProbability);
        textViewDraw = findViewById(R.id.textViewDrawProbability);
        textViewAwayWin = findViewById(R.id.textViewAwayWinProbability);
        textViewMostLikely = findViewById(R.id.textViewMostLikelyOutcome);

        progressHomeWin = findViewById(R.id.progressHomeWin);
        progressDraw = findViewById(R.id.progressDraw);
        progressAwayWin = findViewById(R.id.progressAwayWin);

        textViewHeadToHeadTotal = findViewById(R.id.textViewHeadToHeadTotal);
        textViewHeadToHeadHomeWins = findViewById(R.id.textViewHeadToHeadHomeWins);
        textViewHeadToHeadDraws = findViewById(R.id.textViewHeadToHeadDraws);
        textViewHeadToHeadAwayWins = findViewById(R.id.textViewHeadToHeadAwayWins);
    }

    /**
     * Loads the match and its teams from the database using the match ID
     * that was passed via Intent extras from MatchListActivity.
     * If any critical data is missing, the Activity is closed.
     */
    private void loadMatchAndTeams() {
        // Retrieve match ID from the Intent. Default -1 indicates an error.
        int matchId = getIntent().getIntExtra(MatchListActivity.EXTRA_MATCH_ID, -1);
        if (matchId == -1) {
            Toast.makeText(this, "Δεν βρέθηκε ο αγώνας.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load match details from the database.
        match = loadMatchById(matchId);
        if (match == null) {
            Toast.makeText(this, "Αδυναμία φόρτωσης δεδομένων αγώνα.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load home and away teams using their IDs from the Match object.
        homeTeam = dbHelper.getTeamById(match.getHomeTeamId());
        awayTeam = dbHelper.getTeamById(match.getAwayTeamId());

        // If teams cannot be loaded, there is no point in continuing.
        if (homeTeam == null || awayTeam == null) {
            Toast.makeText(this, "Αδυναμία φόρτωσης ομάδων.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * Loads a Match object from the database using its unique ID.
     *
     * @param matchId ID of the match in the MATCHES table.
     * @return a fully populated Match object, or null if not found.
     */
    @Nullable
    private Match loadMatchById(int matchId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        Match m = null;

        try {
            // Query the MATCHES table for a single row with the specified ID.
            cursor = db.query(
                    DatabaseHelper.TABLE_MATCHES,
                    null, // all columns
                    DatabaseHelper.COL_MATCH_ID + " = ?",
                    new String[]{String.valueOf(matchId)},
                    null,
                    null,
                    null,
                    "1"   // limit 1
            );

            // If a row is found, construct a Match object from the cursor values.
            if (cursor != null && cursor.moveToFirst()) {
                m = new Match();
                m.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_ID)));
                m.setSeason(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_SEASON)));
                m.setMatchday(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_MATCHDAY)));
                m.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_DATE)));
                m.setHomeTeamId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_HOME_TEAM_ID)));
                m.setAwayTeamId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_AWAY_TEAM_ID)));
                m.setHomeGoals(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_HOME_GOALS)));
                m.setAwayGoals(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MATCH_AWAY_GOALS)));
            }
        } finally {
            // Always close the cursor to avoid memory leaks.
            if (cursor != null) cursor.close();
        }

        return m;
    }

    /**
     * Displays basic match information on the screen:
     * - Team names
     * - Match date
     * - Team logos
     *
     * It also sets click listeners on the team names and logos in order
     * to open the detailed team profile screen.
     */
    private void displayMatchInfo() {
        textViewHomeTeamName.setText(homeTeam.getName());
        textViewAwayTeamName.setText(awayTeam.getName());
        textViewDate.setText(match.getDate());

        // Load and display team logos dynamically from drawable resources.
        loadTeamLogo(homeTeam, imageViewHomeLogo);
        loadTeamLogo(awayTeam, imageViewAwayLogo);

        // Click listeners on home team name and logo -> open team detail screen.
        textViewHomeTeamName.setOnClickListener(v -> openTeamDetail(homeTeam));
        imageViewHomeLogo.setOnClickListener(v -> openTeamDetail(homeTeam));

        // Click listeners on away team name and logo -> open team detail screen.
        textViewAwayTeamName.setOnClickListener(v -> openTeamDetail(awayTeam));
        imageViewAwayLogo.setOnClickListener(v -> openTeamDetail(awayTeam));
    }

    /**
     * Calls the PredictionEngine to calculate the probabilities for the match
     * and updates both the text labels and progress bars with the results.
     */
    private void runPredictionAndDisplay() {
        // Ask the PredictionEngine to estimate probabilities for the given pair of teams.
        PredictionResult result = predictionEngine.predictMatch(
                homeTeam.getId(),
                awayTeam.getId()
        );

        // Extract probabilities (0-100) for home win, draw and away win.
        double homeProb = result.getHomeWinProbability();
        double drawProb = result.getDrawProbability();
        double awayProb = result.getAwayWinProbability();

        // Format probabilities as text with one decimal digit and a percentage sign.
        String homeText = String.format(Locale.getDefault(),
                "Νίκη γηπεδούχου: %.1f%%", homeProb);
        String drawText = String.format(Locale.getDefault(),
                "Ισοπαλία: %.1f%%", drawProb);
        String awayText = String.format(Locale.getDefault(),
                "Νίκη φιλοξενούμενου: %.1f%%", awayProb);

        textViewHomeWin.setText(homeText);
        textViewDraw.setText(drawText);
        textViewAwayWin.setText(awayText);

        // Display a textual description of the most likely outcome (e.g. "Home win", "Draw").
        textViewMostLikely.setText(result.getMostLikelyOutcomeDescription());

        // Update the progress bars to visually represent the percentage values.
        if (progressHomeWin != null) {
            progressHomeWin.setProgress((int) Math.round(homeProb));
        }
        if (progressDraw != null) {
            progressDraw.setProgress((int) Math.round(drawProb));
        }
        if (progressAwayWin != null) {
            progressAwayWin.setProgress((int) Math.round(awayProb));
        }
    }

    /**
     * Loads head-to-head statistics between the two teams from the database
     * and displays them in the head-to-head card.
     *
     * Expected format of the stats array:
     * [0] total matches
     * [1] home team wins
     * [2] draws
     * [3] away team wins
     */
    private void loadHeadToHeadStats() {
        if (homeTeam == null || awayTeam == null) return;

        int[] stats = dbHelper.getHeadToHeadStats(homeTeam.getId(), awayTeam.getId());
        if (stats == null || stats.length < 4) return;

        int total = stats[0];
        int homeWins = stats[1];
        int draws = stats[2];
        int awayWins = stats[3];

        textViewHeadToHeadTotal.setText("Συνολικά παιχνίδια: " + total);
        textViewHeadToHeadHomeWins.setText("Νίκες γηπεδούχου: " + homeWins);
        textViewHeadToHeadDraws.setText("Ισοπαλίες: " + draws);
        textViewHeadToHeadAwayWins.setText("Νίκες φιλοξενούμενου: " + awayWins);
    }

    /**
     * Loads and sets the team logo for the given team into the provided ImageView.
     * The logo resource name is stored in the Team model (e.g. "arsenal", "chelsea").
     *
     * @param team       Team whose logo should be displayed.
     * @param imageView  ImageView where the logo will be shown.
     */
    private void loadTeamLogo(Team team, ImageView imageView) {
        if (team == null || imageView == null) return;

        String logoName = team.getLogoResName();
        if (logoName == null || logoName.isEmpty()) return;

        // Get the drawable resource ID by name.
        int resId = getResources().getIdentifier(
                logoName,
                "drawable",
                getPackageName()
        );

        // If the resource exists, set it as the image.
        if (resId != 0) {
            imageView.setImageResource(resId);
        }
    }

    /**
     * Opens the team detail screen (TeamDetailActivity) for the selected team.
     * The team ID and current season are passed through Intent extras.
     */
    private void openTeamDetail(Team team) {
        if (team == null || match == null) return;

        Intent intent = new Intent(MatchDetailActivity.this, TeamDetailActivity.class);
        intent.putExtra(TeamDetailActivity.EXTRA_TEAM_ID, team.getId());
        intent.putExtra(TeamDetailActivity.EXTRA_SEASON, match.getSeason());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close database helper to release resources when the Activity is destroyed.
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
