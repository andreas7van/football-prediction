package com.example.footballprediction.data;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Utility class responsible for copying the pre-populated database
 * file (football_prediction.db) from the application's assets folder
 * to the internal storage location used by SQLite databases.
 *
 * This allows the app to ship with a ready-made database that already
 * contains matches, teams and historical data.
 */
public class DatabaseCopier {

    private static final String TAG = "DatabaseCopier";

    /**
     * Copies the database from assets to the app's internal database
     * directory if it does not already exist.
     *
     * This method is typically called once at application startup
     * (e.g. in MainActivity.onCreate()).
     */
    public static void copyIfNeeded(Context context) {
        // Target location of the SQLite database file in internal storage.
        File dbFile = context.getDatabasePath(DatabaseHelper.DATABASE_NAME);

        // If the database file already exists, no action is required.
        if (dbFile.exists()) {
            Log.d(TAG, "Database already exists: " + dbFile.getAbsolutePath());
            return;
        }

        // Ensure that the /databases directory exists.
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        AssetManager assetManager = context.getAssets();

        // Use try-with-resources to automatically close streams.
        try (InputStream is = assetManager.open(DatabaseHelper.DATABASE_NAME);
             OutputStream os = new FileOutputStream(dbFile)) {

            // Buffer used to transfer data from the asset file to the destination file.
            byte[] buffer = new byte[8192];
            int length;

            // Read chunks from the input stream and write them to the output stream.
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            os.flush();

            Log.d(TAG, "Database copied to: " + dbFile.getAbsolutePath());

        } catch (IOException e) {
            // Log any error that occurs during the copy process.
            Log.e(TAG, "Error copying database from assets", e);
        }
    }
}
