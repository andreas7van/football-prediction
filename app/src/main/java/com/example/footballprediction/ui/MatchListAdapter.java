package com.example.footballprediction.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballprediction.R;
import com.example.footballprediction.data.DatabaseHelper;
import com.example.footballprediction.model.Match;
import com.example.footballprediction.model.Team;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView Adapter responsible for displaying a list of matches.
 *
 * For each row (item) it shows:
 * - Home team logo and name
 * - "vs"
 * - Away team logo and name
 * - Match date
 *
 * It also notifies a listener when the user taps on a match item.
 */
public class MatchListAdapter extends RecyclerView.Adapter<MatchListAdapter.MatchViewHolder> {

    /**
     * Listener interface used to notify when a match item is clicked.
     * Implemented by MatchListActivity.
     */
    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }

    // Current list of matches displayed by the RecyclerView.
    private List<Match> matches;

    // Helper for loading team data from the database (team names, logos, etc.).
    private final DatabaseHelper dbHelper;

    // Callback for click events on match items.
    private final OnMatchClickListener listener;

    /**
     * Simple in-memory cache for Team objects keyed by team ID.
     * This avoids repeated database queries for the same team.
     */
    private final Map<Integer, Team> teamCache = new HashMap<>();

    /**
     * Constructs a new adapter instance.
     *
     * @param matches  initial list of matches to display
     * @param dbHelper helper used to retrieve team information
     * @param listener callback for match click events
     */
    public MatchListAdapter(@NonNull List<Match> matches,
                            @NonNull DatabaseHelper dbHelper,
                            @NonNull OnMatchClickListener listener) {
        this.matches = matches;
        this.dbHelper = dbHelper;
        this.listener = listener;
    }

    /**
     * Updates the list of matches displayed by the adapter and refreshes the UI.
     *
     * @param matches new list of matches to display
     */
    public void setMatches(@NonNull List<Match> matches) {
        this.matches = matches;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the XML layout for a single match item.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_match, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        // Get the match that corresponds to this row.
        Match match = matches.get(position);

        // Load home and away teams (from cache or database).
        Team homeTeam = getTeamFromCache(match.getHomeTeamId());
        Team awayTeam = getTeamFromCache(match.getAwayTeamId());

        // Bind home team name and logo.
        if (homeTeam != null) {
            holder.textViewHomeTeam.setText(homeTeam.getName());
            loadTeamLogoIntoImageView(homeTeam, holder.imageViewHomeLogo, holder.itemView);
        } else {
            // Fallback text if team cannot be loaded.
            holder.textViewHomeTeam.setText("Home");
        }

        // Bind away team name and logo.
        if (awayTeam != null) {
            holder.textViewAwayTeam.setText(awayTeam.getName());
            loadTeamLogoIntoImageView(awayTeam, holder.imageViewAwayLogo, holder.itemView);
        } else {
            // Fallback text if team cannot be loaded.
            holder.textViewAwayTeam.setText("Away");
        }

        // Display match date.
        holder.textViewDate.setText(match.getDate());

        // Handle click on the entire row to open match details.
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMatchClick(match);
            }
        });
    }

    @Override
    public int getItemCount() {
        return matches != null ? matches.size() : 0;
    }

    /**
     * Returns a Team object from the cache if available, otherwise
     * retrieves it from the database and stores it in the cache.
     *
     * @param teamId ID of the team to retrieve.
     * @return Team object or null if not found.
     */
    private Team getTeamFromCache(int teamId) {
        // If the team is already in cache, return it immediately.
        if (teamCache.containsKey(teamId)) {
            return teamCache.get(teamId);
        }

        // Otherwise, load it from the database.
        Team t = dbHelper.getTeamById(teamId);
        if (t != null) {
            teamCache.put(teamId, t);
        }
        return t;
    }

    /**
     * Loads the team logo into the given ImageView based on the
     * resource name stored in the Team model (logo_res_name).
     *
     * @param team      Team whose logo should be displayed.
     * @param imageView ImageView to update.
     * @param itemView  Root view used to access resources and package name.
     */
    private void loadTeamLogoIntoImageView(Team team, ImageView imageView, View itemView) {
        if (team == null || imageView == null || itemView == null) return;

        String logoName = team.getLogoResName();
        if (logoName == null || logoName.isEmpty()) return;

        // Retrieve the drawable resource ID from its string name.
        int resId = itemView.getContext()
                .getResources()
                .getIdentifier(
                        logoName,
                        "drawable",
                        itemView.getContext().getPackageName()
                );

        // If the resource exists, set it as the image.
        if (resId != 0) {
            imageView.setImageResource(resId);
        }
    }

    // ----------------------- ViewHolder -----------------------

    /**
     * ViewHolder class that holds references to the views of a single match item.
     * This avoids repeated calls to findViewById and improves performance.
     */
    static class MatchViewHolder extends RecyclerView.ViewHolder {

        ImageView imageViewHomeLogo;
        TextView textViewHomeTeam;
        TextView textViewVs;
        TextView textViewAwayTeam;
        ImageView imageViewAwayLogo;
        TextView textViewDate;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);

            imageViewHomeLogo = itemView.findViewById(R.id.imageViewHomeLogo);
            textViewHomeTeam = itemView.findViewById(R.id.textViewHomeTeam);
            textViewVs = itemView.findViewById(R.id.textViewVs);
            textViewAwayTeam = itemView.findViewById(R.id.textViewAwayTeam);
            imageViewAwayLogo = itemView.findViewById(R.id.imageViewAwayLogo);
            textViewDate = itemView.findViewById(R.id.textViewMatchDate);
        }
    }
}
