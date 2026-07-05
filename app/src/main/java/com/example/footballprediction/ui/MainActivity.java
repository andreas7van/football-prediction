package com.example.footballprediction.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.footballprediction.R;
import com.example.footballprediction.data.DatabaseCopier;
import com.example.footballprediction.data.DatabaseHelper;

/**
 * Main screen of the application.
 * The user selects a season and a matchday and then navigates
 * to the list of matches for the selected Premier League round.
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Intent extra key for passing the selected season
     * to the next Activity.
     */
    public static final String EXTRA_SEASON =
            "com.example.footballprediction.EXTRA_SEASON";

    /**
     * Intent extra key for passing the selected matchday
     * (round) to the next Activity.
     */
    public static final String EXTRA_MATCHDAY =
            "com.example.footballprediction.EXTRA_MATCHDAY";

    /**
     * List of available seasons shown in the season spinner.
     * These correspond to the seasons that exist in the local database.
     */
    private static final String[] SEASONS = new String[]{
            "2015-16",
            "2016-17",
            "2017-18",
            "2018-19",
            "2019-20",
            "2020-21",
            "2021-22",
            "2022/23",
            "2023/24",
            "2024/25"
    };

    /**
     * Maximum number of matchdays (rounds) per season.
     * 38 is enough for most European football leagues
     * (e.g., Premier League).
     */
    private static final int MAX_MATCHDAYS = 38;

    // UI components
    private Spinner spinnerSeason;
    private Spinner spinnerMatchday;
    private Button buttonShowMatches;

    // Helper for interacting with the local SQLite database.
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Copy the pre-populated database from assets to internal storage
        // if it does not already exist.
        DatabaseCopier.copyIfNeeded(this);

        // Initialize the database helper so that the database
        // is ready for use by the rest of the app.
        dbHelper = new DatabaseHelper(this);

        // Bind UI components and set up the screen.
        initViews();
        setupSeasonSpinner();
        setupMatchdaySpinner();
        setupButton();
    }

    /**
     * Finds and assigns all necessary views from the layout.
     */
    private void initViews() {
        spinnerSeason = findViewById(R.id.spinnerSeason);
        spinnerMatchday = findViewById(R.id.spinnerMatchday);
        buttonShowMatches = findViewById(R.id.buttonShowMatches);
    }

    /**
     * Configures the season spinner with the predefined list of seasons.
     * The last season in the array is selected by default.
     */
    private void setupSeasonSpinner() {
        // Adapter that connects the SEASONS array to the spinner UI.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                SEASONS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSeason.setAdapter(adapter);

        // Default selection: last season in the list (most recent).
        spinnerSeason.setSelection(SEASONS.length - 1);
    }

    /**
     * Configures the matchday spinner with values from 1 to MAX_MATCHDAYS.
     */
    private void setupMatchdaySpinner() {
        // Create an array of strings "1", "2", ..., "MAX_MATCHDAYS".
        String[] matchdays = new String[MAX_MATCHDAYS];
        for (int i = 0; i < MAX_MATCHDAYS; i++) {
            matchdays[i] = String.valueOf(i + 1);
        }

        // Adapter to display the matchdays in the spinner.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                matchdays
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMatchday.setAdapter(adapter);

        // Default selection: first matchday.
        spinnerMatchday.setSelection(0);
    }

    /**
     * Sets up the click listener for the "Show Matches" button.
     * When pressed, it validates the user input and starts the
     * MatchListActivity, passing the selected season and matchday.
     */
    private void setupButton() {
        buttonShowMatches.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Read selected season and matchday from the spinners.
                String season = (String) spinnerSeason.getSelectedItem();
                String matchdayStr = (String) spinnerMatchday.getSelectedItem();

                // Basic validation: user must select both values.
                if (season == null || matchdayStr == null) {
                    Toast.makeText(
                            MainActivity.this,
                            "Παρακαλώ επέλεξε σεζόν και αγωνιστική.",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                // Convert matchday from String to int.
                int matchday = Integer.parseInt(matchdayStr);

                // Create an explicit intent for MatchListActivity
                // and attach the selected parameters as extras.
                Intent intent = new Intent(MainActivity.this, MatchListActivity.class);
                intent.putExtra(EXTRA_SEASON, season);
                intent.putExtra(EXTRA_MATCHDAY, matchday);

                // Start the next screen where the user will see
                // the list of matches and their predicted outcomes.
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Ensure that database resources are released
        // when the Activity is destroyed.
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
