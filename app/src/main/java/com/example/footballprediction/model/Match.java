package com.example.footballprediction.model;

/**
 * Represents a single Premier League match.
 *
 * This model is used to store:
 * - basic identification info (id, season, matchday, date)
 * - the two participating teams (home and away team IDs)
 * - the final score (goals of home and away team)
 */
public class Match {

    // Unique identifier of the match in the local database.
    private int id;

    // Season in which the match is played (e.g. "2020-21").
    private String season;

    // Matchday (round number) of the league (1..38).
    private int matchday;

    // Date of the match (as a String; format depends on the stored data).
    private String date;

    // ID of the home team (foreign key referencing the Team table).
    private int homeTeamId;

    // ID of the away team (foreign key referencing the Team table).
    private int awayTeamId;

    // Number of goals scored by the home team.
    private int homeGoals;

    // Number of goals scored by the away team.
    private int awayGoals;

    /**
     * Default constructor.
     * Required by some frameworks and useful when creating
     * an empty Match object and filling it step by step.
     */
    public Match() {
    }

    /**
     * Full constructor to create a complete Match instance.
     *
     * @param id          unique identifier of the match
     * @param season      league season (e.g. "2019-20")
     * @param matchday    matchday number within the season
     * @param date        date of the match
     * @param homeTeamId  ID of the home team
     * @param awayTeamId  ID of the away team
     * @param homeGoals   goals scored by the home team
     * @param awayGoals   goals scored by the away team
     */
    public Match(int id, String season, int matchday, String date,
                 int homeTeamId, int awayTeamId,
                 int homeGoals, int awayGoals) {
        this.id = id;
        this.season = season;
        this.matchday = matchday;
        this.date = date;
        this.homeTeamId = homeTeamId;
        this.awayTeamId = awayTeamId;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }

    // ------------------- Getters & Setters -------------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public int getMatchday() {
        return matchday;
    }

    public void setMatchday(int matchday) {
        this.matchday = matchday;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getHomeTeamId() {
        return homeTeamId;
    }

    public void setHomeTeamId(int homeTeamId) {
        this.homeTeamId = homeTeamId;
    }

    public int getAwayTeamId() {
        return awayTeamId;
    }

    public void setAwayTeamId(int awayTeamId) {
        this.awayTeamId = awayTeamId;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public void setHomeGoals(int homeGoals) {
        this.homeGoals = homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public void setAwayGoals(int awayGoals) {
        this.awayGoals = awayGoals;
    }

    /**
     * Returns true if the match has already been played,
     * i.e. both teams have a non-negative number of goals.
     *
     * This is useful to distinguish between:
     * - future / scheduled matches (no result yet)
     * - completed matches (with a known final score)
     */
    public boolean isPlayed() {
        return homeGoals >= 0 && awayGoals >= 0;
    }
}
