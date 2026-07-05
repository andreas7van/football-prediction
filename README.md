# FootballPrediction ⚽

An offline Android application that predicts the outcome (1‑X‑2) of English Premier League matches using ten seasons of historical results stored in a local SQLite database.

Developed as my BSc thesis project.

## Features

- Browse fixtures for **10 Premier League seasons (2015/16 – 2024/25)**, matchday by matchday
- **1‑X‑2 prediction engine**: estimates home win / draw / away win probabilities for any fixture
- Team detail screens with historical performance and club crests
- Match detail screen showing the computed probabilities and the sample size behind them
- Fully **offline** — all data ships with the app in a pre‑populated SQLite database

## How the prediction works

The `PredictionEngine` combines three signals with weighted averages:

1. The home team's historical performance **in home matches**
2. The away team's historical performance **in away matches**
3. Overall league tendencies (league‑wide home win / draw / away win rates), used both as a blending prior and as a fallback when a team has little or no data

The result is a normalized probability distribution over the three outcomes, together with the number of matches it was based on, so the user can judge how reliable the estimate is.

## Tech stack

- **Java** (application code) on Android, single‑activity‑per‑screen architecture
- **XML layouts** with Material Components, `RecyclerView` and `CardView`
- **SQLite** via `SQLiteOpenHelper`; the pre‑built database is copied from `assets/` on first launch
- **Gradle (Kotlin DSL)** with a version catalog (`libs.versions.toml`)
- Min SDK 24, target SDK 35

## Project structure

```
app/src/main/java/com/example/footballprediction/
├── data/
│   ├── DatabaseHelper.java     # Schema + query layer for teams and matches
│   └── DatabaseCopier.java     # Copies the bundled SQLite DB from assets
├── logic/
│   └── PredictionEngine.java   # 1-X-2 probability calculation
├── model/
│   ├── Team.java
│   ├── Match.java
│   └── PredictionResult.java
└── ui/
    ├── MainActivity.java        # Season + matchday selection
    ├── MatchListActivity.java   # Fixtures of the selected round
    ├── MatchListAdapter.java
    ├── MatchDetailActivity.java # Prediction for a fixture
    └── TeamDetailActivity.java  # Team history and stats
```

## Building and running

1. Clone the repository
2. Open the project in **Android Studio** (Ladybug or newer)
3. Let Gradle sync, then run the `app` configuration on an emulator or device (API 24+)

No API keys or network access are required — everything runs locally.

## Screenshots

<!-- TODO: add screenshots, e.g.
| Home | Match list | Prediction |
|---|---|---|
| ![home](docs/screenshots/home.png) | ![list](docs/screenshots/list.png) | ![prediction](docs/screenshots/prediction.png) |
-->

## Disclaimer

Predictions are statistical estimates based on historical results only and are intended for educational purposes.
