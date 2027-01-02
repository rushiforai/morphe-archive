package dev.ytmruskippper.skipper;

import android.content.Context;
import android.content.SharedPreferences;

/** Counts cache hits and MusicBrainz lookups since the cache was last cleared. */
final class Statistics {
    static final String CACHE_HITS = "cache_hits";
    static final String LOOKUPS = "lookups";
    static final String FAILED_LOOKUPS = "failed_lookups";
    private static final String SINCE = "since";

    private Statistics() {}

    static synchronized void count(String name) {
        SharedPreferences preferences = preferences();
        if (preferences == null) return;
        SharedPreferences.Editor editor = preferences.edit().putLong(name, preferences.getLong(name, 0) + 1);
        if (!preferences.contains(SINCE)) editor.putLong(SINCE, System.currentTimeMillis());
        editor.apply();
    }

    static long get(String name) {
        SharedPreferences preferences = preferences();
        return preferences == null ? 0 : preferences.getLong(name, 0);
    }

    /** When counting started, or 0 if nothing was counted yet. */
    static long since() {
        return get(SINCE);
    }

    static synchronized void clear() {
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().clear().apply();
    }

    private static SharedPreferences preferences() {
        Context context = SkipperSettings.context();
        return context == null ? null : context.getSharedPreferences("ytm_ru_skippper_statistics", Context.MODE_PRIVATE);
    }
}
