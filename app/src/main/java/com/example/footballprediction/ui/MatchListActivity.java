package com.example.footballprediction.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballprediction.R;
import com.example.footballprediction.data.DatabaseHelper;
import com.example.footballprediction.model.Match;
import com.example.footballprediction.model.Team;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen that displays a list of matches.
 *
 * Behavior:
 * - When the filter is "Όλες οι ομάδες" (All teams):
 *      shows ONLY the matches of the specific matchday (round)
 *      that was passed from MainActivity.
 *
 * - When the user selects a specific team:
 *      shows ALL matches of that team within the selected season.
 */
public class MatchListActivity extends AppCompatActivity
        implements MatchListAdapter.OnMatchClickListener {

    /**
     * Intent extra key for passing the selected match ID
     * to MatchDetailActivity.
     */
    public static final String EXTRA_MATCH_ID =
            "com.example.footballprediction.EXTRA_MATCH_ID";

    // UI components
    private RecyclerView recyclerViewMatches;
    private TextView textViewTitle;
    private TextView textViewEmpty;
    private Spinner spinnerFilterTeam;

    // Helper for interacting with the local SQLite database
    private DatabaseHelper dbHelper;

    // Adapter for the RecyclerView that displays the list of matches
    private MatchListAdapter adapter;

    // Current season and matchday (passed from MainActivity)
    private String season;
    private int matchday;

    // Matches for the specific matchday (used for the default view)
    private List<Match> matchdayMatches = new ArrayList<>();

    // All teams for the team filter spinner
    private List<Team> allTeams = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_list);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Bind views, read input parameters, and set up UI components
        initViews();
        readExtras();
        setupRecyclerView();
        setupTeamFilterSpinner();
        loadMatchdayMatches();
    }

    /**
     * Binds all views from the XML layout to fields.
     */
    private void initViews() {
        recyclerViewMatches = findViewById(R.id.recyclerViewMatches);
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        spinnerFilterTeam = findViewById(R.id.spinnerFilterTeam);
    }

    /**
     * Reads the season and matchday from the Intent
     * that was sent by MainActivity.
     */
    private void readExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            season = intent.getStringExtra(MainActivity.EXTRA_SEASON);
            matchday = intent.getIntExtra(MainActivity.EXTRA_MATCHDAY, 1);
        }

        // Fallback in case season is missing (should normally not happen)
        if (season == null) {
            season = "2015-2016";
        }

        updateTitleForMatchday();
    }

    /**
     * Updates the screen title to show the selected season and matchday.
     * Used when the filter is "All teams".
     */
    private void updateTitleForMatchday() {
        String title = "Premier League " + season + "  - Αγωνιστική " + matchday;
        textViewTitle.setText(title);
    }

    /**
     * Updates the screen title to show the selected season
     * and the selected team (for "all matches of this team").
     */
    private void updateTitleForTeam(String teamName) {
        String title = "Premier League " + season + "  - " + teamName + " (όλοι οι αγώνες)";
        textViewTitle.setText(title);
    }

    /**
     * Sets up the RecyclerView with a LinearLayoutManager and an empty adapter.
     * The real data will be set later via adapter.setMatches(...).
     */
    private void setupRecyclerView() {
        recyclerViewMatches.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MatchListAdapter(new ArrayList<Match>(), dbHelper, this);
        recyclerViewMatches.setAdapter(adapter);
    }

    /**
     * Configures the team filter spinner.
     *
     * Spinner entries:
     * - Position 0: "Όλες οι ομάδες" (All teams)
     * - Positions 1..N: one entry per team name from the database.
     */
    private void setupTeamFilterSpinner() {
        // Load list of all teams from the database.
        allTeams = dbHelper.getAllTeams();

        // Prepare spinner items: first "All teams", then each team name.
        List<String> items = new ArrayList<>();
        items.add("Όλες οι ομάδες");
        for (Team t : allTeams) {
            items.add(t.getName());
        }

        // Create a simple ArrayAdapter for the spinner.
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                items
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterTeam.setAdapter(spinnerAdapter);

        // When the user selects an item, apply the corresponding filter.
        spinnerFilterTeam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id
            ) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No action needed in this case.
            }
        });
    }

    /**
     * Loads all matches for the specific matchday (default view for this Activity).
     * If there are no matches, a message is displayed instead of the list.
     */
    private void loadMatchdayMatches() {
        // Query the database for all matches in the given season and matchday.
        List<Match> matches = dbHelper.getMatchesByMatchday(season, matchday);

        if (matches == null || matches.isEmpty()) {
            // No matches found: clear the list and show the "empty" message.
            matchdayMatches.clear();
            adapter.setMatches(new ArrayList<>());
            textViewEmpty.setVisibility(View.VISIBLE);
            recyclerViewMatches.setVisibility(View.GONE);
            textViewEmpty.setText("Δεν βρέθηκαν αγώνες για την επιλεγμένη αγωνιστική.");
        } else {
            // Matches found: store them and update the RecyclerView.
            matchdayMatches = matches;
            textViewEmpty.setVisibility(View.GONE);
            recyclerViewMatches.setVisibility(View.VISIBLE);
            adapter.setMatches(matchdayMatches);
        }
    }

    /**
     * Applies the selected filter based on the spinner value:
     *  - Position 0 -> "Όλες οι ομάδες" (All teams) -> show matchday matches
     *  - Any other position -> show all matches of the selected team in the season
     */
    private void applyFilter() {
        int pos = spinnerFilterTeam.getSelectedItemPosition();

        // Case 1: "All teams" -> show matches for the selected matchday.
        if (pos <= 0) {
            updateTitleForMatchday();

            if (matchdayMatches == null || matchdayMatches.isEmpty()) {
                textViewEmpty.setVisibility(View.VISIBLE);
                recyclerViewMatches.setVisibility(View.GONE);
                textViewEmpty.setText("Δεν βρέθηκαν αγώνες για την επιλεγμένη αγωνιστική.");
                adapter.setMatches(new ArrayList<>());
            } else {
                textViewEmpty.setVisibility(View.GONE);
                recyclerViewMatches.setVisibility(View.VISIBLE);
                adapter.setMatches(matchdayMatches);
            }
            return;
        }

        // Case 2: specific team selected.
        String selectedTeamName = (String) spinnerFilterTeam.getItemAtPosition(pos);
        int selectedTeamId = -1;

        // Find the team ID that corresponds to the selected name.
        for (Team t : allTeams) {
            if (t.getName().equals(selectedTeamName)) {
                selectedTeamId = t.getId();
                break;
            }
        }

        // Safety check: if no matching ID found, show an error.
        if (selectedTeamId == -1) {
            Toast.makeText(this, "Σφάλμα επιλογής ομάδας.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Query the database for ALL matches of this team in the current season.
        List<Match> matchesOfTeamInSeason =
                dbHelper.getMatchesBySeasonAndTeam(season, selectedTeamId);

        if (matchesOfTeamInSeason == null || matchesOfTeamInSeason.isEmpty()) {
            // No matches found for this team in the season.
            adapter.setMatches(new ArrayList<>());
            textViewEmpty.setVisibility(View.VISIBLE);
            recyclerViewMatches.setVisibility(View.GONE);
            textViewEmpty.setText("Δεν βρέθηκαν αγώνες για αυτή την ομάδα σε αυτή τη σεζόν.");
        } else {
            // Matches found: update title and RecyclerView.
            updateTitleForTeam(selectedTeamName);
            textViewEmpty.setVisibility(View.GONE);
            recyclerViewMatches.setVisibility(View.VISIBLE);
            adapter.setMatches(matchesOfTeamInSeason);
        }
    }

    /**
     * Callback from the adapter when the user clicks on a match item.
     * Opens MatchDetailActivity for the selected match.
     */
    @Override
    public void onMatchClick(Match match) {
        if (match == null) {
            Toast.makeText(this, "Σφάλμα επιλογής αγώνα.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an Intent for MatchDetailActivity and pass the match ID.
        Intent intent = new Intent(MatchListActivity.this, MatchDetailActivity.class);
        intent.putExtra(EXTRA_MATCH_ID, match.getId());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close the database helper to release resources when leaving the Activity.
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
