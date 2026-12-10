package com.example.webviewstarter;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Central storage for the start URL.
 * Both MainActivity and SettingsActivity read/write through here,
 * so the value survives app restarts.
 */
public final class UrlStore {

    // Default start URL, used only until the user saves a different one.
    public static final String DEFAULT_START_URL =
            "https://netmirror.plus/";

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_START_URL = "start_url";

    private UrlStore() {
    }

    /** Returns the currently configured start URL. */
    public static String getStartUrl(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_START_URL, DEFAULT_START_URL);
    }

    /** Saves a new start URL so it survives app restarts. */
    public static void setStartUrl(Context context, String url) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_START_URL, url)
                .apply();
    }
}
