package com.example.footballprediction.model;

/**
 * Represents a single Premier League team.
 *
 * This model is used throughout the application to:
 * - display team information (name, short name, logo)
 * - link matches to the corresponding teams via their IDs
 */
public class Team {

    // Unique identifier of the team in the local database.
    private int id;

    // Full name of the team (e.g. "Manchester United").
    private String name;

    // Short name or abbreviation (e.g. "Man Utd").
    private String shortName;

    // Optional team code (could be used as a unique identifier, e.g. "MUN").
    private String code;

    /**
     * Name of the drawable resource that contains the team logo.
     * Example: "arsenal", "chelsea", etc.
     * This is used to dynamically load the correct logo at runtime.
     */
    private String logoResName;

    /**
     * Default constructor.
     * Useful when creating an empty Team object and populating it later.
     */
    public Team() {
    }

    /**
     * Full constructor to create a Team instance with all properties.
     *
     * @param id          unique identifier of the team
     * @param name        full name of the team
     * @param shortName   short name / abbreviation
     * @param code        optional code of the team
     * @param logoResName drawable resource name for the team logo
     */
    public Team(int id, String name, String shortName, String code, String logoResName) {
        this.id = id;
        this.name = name;
        this.shortName = shortName;
        this.code = code;
        this.logoResName = logoResName;
    }

    // ------------------- Getters & Setters -------------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLogoResName() {
        return logoResName;
    }

    public void setLogoResName(String logoResName) {
        this.logoResName = logoResName;
    }
}
