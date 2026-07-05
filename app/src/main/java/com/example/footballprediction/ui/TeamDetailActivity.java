package com.example.footballprediction.ui;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.footballprediction.R;
import com.example.footballprediction.data.DatabaseHelper;
import com.example.footballprediction.model.Match;
import com.example.footballprediction.model.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Activity that displays detailed information about a single team
 * for a specific season.
 *
 * It shows:
 * - Team logo, full name and short name
 * - Season statistics (matches, wins, draws, losses, goals for/against)
 * - A list of the last 5 matches of the team in that season
 */
public class TeamDetailActivity extends AppCompatActivity {

    /**
     * Intent extra key for passing the selected team ID.
     */
    public static final String EXTRA_TEAM_ID =
            "com.example.footballprediction.EXTRA_TEAM_ID";

    /**
     * Intent extra key for passing the selected season.
     */
    public static final String EXTRA_SEASON =
            "com.example.footballprediction.EXTRA_SEASON";

    // UI elements for team header
    private ImageView imageViewTeamLogo;
    private TextView textViewTeamName;
    private TextView textViewTeamShortName;
    private TextView textViewSeasonTitle;

    // UI elements for season statistics
    private TextView textViewMatches;
    private TextView textViewWins;
    private TextView textViewDraws;
    private TextView textViewLosses;
    private TextView textViewGoalsFor;
    private TextView textViewGoalsAgainst;

    // Container where last matches are dynamically added as TextViews
    private LinearLayout layoutLastMatches;

    // Database helper for SQLite access
    private DatabaseHelper dbHelper;

    // Currently selected team and season
    private Team team;
    private String season;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_detail);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Bind all view references
        initViews();

        // Load team information and statistics from the database
        loadTeamAndStats();
    }

    /**
     * Finds and assigns all views from the XML layout.
     */
    private void initViews() {
        imageViewTeamLogo = findViewById(R.id.imageViewTeamLogo);
        textViewTeamName = findViewById(R.id.textViewTeamName);
        textViewTeamShortName = findViewById(R.id.textViewTeamShortName);
        textViewSeasonTitle = findViewById(R.id.textViewSeasonTitle);

        textViewMatches = findViewById(R.id.textViewMatches);
        textViewWins = findViewById(R.id.textViewWins);
        textViewDraws = findViewById(R.id.textViewDraws);
        textViewLosses = findViewById(R.id.textViewLosses);
        textViewGoalsFor = findViewById(R.id.textViewGoalsFor);
        textViewGoalsAgainst = findViewById(R.id.textViewGoalsAgainst);

        layoutLastMatches = findViewById(R.id.layoutLastMatches);
    }

    /**
     * Reads the team ID and season from the Intent extras,
     * loads the corresponding Team object from the database,
     * and then calculates and displays its statistics.
     */
    private void loadTeamAndStats() {
        // Read parameters from the Intent.
        int teamId = getIntent().getIntExtra(EXTRA_TEAM_ID, -1);
        season = getIntent().getStringExtra(EXTRA_SEASON);

        // Basic validation of input data.
        if (teamId == -1 || season == null) {
            Toast.makeText(this, "Λάθος δεδομένα ομάδας.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load team details from the database.
        team = dbHelper.getTeamById(teamId);
        if (team == null) {
            Toast.makeText(this, "Δεν βρέθηκε η ομάδα.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display team name and short name.
        textViewTeamName.setText(team.getName());
        textViewTeamShortName.setText(team.getShortName() != null ? team.getShortName() : "");

        // Display season title for the statistics section.
        textViewSeasonTitle.setText(
                String.format(Locale.getDefault(), "Στατιστικά σεζόν %s", season)
        );

        // Load and display the team logo.
        loadTeamLogo();

        // Retrieve all matches of the team for the given season.
        List<Match> matches = dbHelper.getMatchesBySeasonAndTeam(season, team.getId());

        // Compute and show season statistics (wins, draws, goals, etc.).
        computeAndDisplaySeasonStats(matches);

        // Populate the "last matches" section with up to 5 recent matches.
        populateLastMatches(matches);
    }

    /**
     * Loads the team logo from resources using the logo resource name
     * stored in the Team model (logo_res_name) and sets it to the ImageView.
     */
    private void loadTeamLogo() {
        if (team == null) return;

        String logoName = team.getLogoResName();
        if (logoName == null || logoName.isEmpty()) return;

        int resId = getResources().getIdentifier(
                logoName,
                "drawable",
                getPackageName()
        );

        if (resId != 0) {
            imageViewTeamLogo.setImageResource(resId);
        }
    }

    /**
     * Computes season statistics for the given list of matches:
     * - total matches
     * - wins
     * - draws
     * - losses
     * - goals for
     * - goals against
     *
     * and displays them in the corresponding TextViews.
     *
     * @param matches all matches of this team for the selected season.
     */
    private void computeAndDisplaySeasonStats(List<Match> matches) {
        if (matches == null) matches = new ArrayList<>();

        int total = matches.size();
        int wins = 0;
        int draws = 0;
        int losses = 0;
        int goalsFor = 0;
        int goalsAgainst = 0;

        int teamId = team.getId();

        // Iterate over each match and update counters accordingly.
        for (Match m : matches) {
            boolean isHome = (m.getHomeTeamId() == teamId);
            int homeGoals = m.getHomeGoals();
            int awayGoals = m.getAwayGoals();

            // Goals for and against depend on whether the team is home or away.
            int gf = isHome ? homeGoals : awayGoals;
            int ga = isHome ? awayGoals : homeGoals;

            goalsFor += gf;
            goalsAgainst += ga;

            // Determine match result from the perspective of this team.
            if (homeGoals == awayGoals) {
                draws++;
            } else {
                boolean teamWon = (isHome && homeGoals > awayGoals)
                        || (!isHome && awayGoals > homeGoals);
                if (teamWon) {
                    wins++;
                } else {
                    losses++;
                }
            }
        }

        // Display computed statistics in the UI.
        textViewMatches.setText("Αγώνες: " + total);
        textViewWins.setText("Νίκες: " + wins);
        textViewDraws.setText("Ισοπαλίες: " + draws);
        textViewLosses.setText("Ήττες: " + losses);
        textViewGoalsFor.setText("Γκολ υπέρ: " + goalsFor);
        textViewGoalsAgainst.setText("Γκολ κατά: " + goalsAgainst);
    }

    /**
     * Fills the layout with the last 5 matches of the team (if available).
     * Each match is represented as a dynamically created TextView.
     *
     * @param matches all matches of the team in the selected season.
     */
    private void populateLastMatches(List<Match> matches) {
        // Clear any previous views.
        layoutLastMatches.removeAllViews();

        // If there are no matches, show a simple message.
        if (matches == null || matches.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Δεν υπάρχουν αγώνες για αυτή τη σεζόν.");
            tv.setTextColor(getResources().getColor(android.R.color.white));
            tv.setTextSize(14f);
            layoutLastMatches.addView(tv);
            return;
        }

        int size = matches.size();
        int count = Math.min(5, size);  // Show up to 5 last matches.

        int teamId = team.getId();

        // Iterate from the last matches backwards (most recent ones).
        for (int i = size - count; i < size; i++) {
            Match m = matches.get(i);

            boolean isHome = (m.getHomeTeamId() == teamId);
            int opponentId = isHome ? m.getAwayTeamId() : m.getHomeTeamId();

            // Load opponent team details from database.
            Team opponent = dbHelper.getTeamById(opponentId);

            String opponentName = (opponent != null) ? opponent.getName() : "Άγνωστη ομάδα";
            String homeAway = isHome ? "εντός" : "εκτός";

            // Example line: "2020-09-12  vs Chelsea (εντός)  2 - 0"
            String line = String.format(
                    Locale.getDefault(),
                    "%s  vs %s (%s)  %d - %d",
                    m.getDate(),
                    opponentName,
                    homeAway,
                    m.getHomeGoals(),
                    m.getAwayGoals()
            );

            // Create a TextView for this match and add it to the layout.
            TextView tv = new TextView(this);
            tv.setText(line);
            tv.setTextColor(getResources().getColor(android.R.color.white));
            tv.setTextSize(14f);
            tv.setPadding(0, 8, 0, 0);

            layoutLastMatches.addView(tv);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close database helper to free resources when the Activity is destroyed.
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
