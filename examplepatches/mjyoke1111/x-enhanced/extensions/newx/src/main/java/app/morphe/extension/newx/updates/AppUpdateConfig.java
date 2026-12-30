package app.morphe.extension.newx.updates;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Utils;

/**
 * Configuration and persistent preferences for X Enhanced's in-app updater.
 *
 * <p>{@link #isPatchEnabled()} and {@link #getBakedFeedUrl()} are patched via {@code returnEarly}
 * by {@code AppUpdatesPatch.kt} at patch time.</p>
 */
public final class AppUpdateConfig {
    public static final String GITHUB_LATEST_RELEASE_URL =
            "https://api.github.com/repos/mjyoke1111/x-enhanced/releases/latest";
    public static final String GITHUB_RELEASES_WEB_URL =
            "https://github.com/mjyoke1111/x-enhanced/releases";
    public static final long AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    // Own preference namespace: never inherit a Piko build's saved update feed or check state.
    // Patched X builds keep app data across re-install, so the old shared piko_newx_updates
    // file can carry a Piko-hosted feed URL into an X Enhanced install and make it offer Piko's
    // release. A fresh name keeps X Enhanced updates sourced from X Enhanced only.
    static final String PREFS_NAME = "xenhanced_updates";
    // The legacy piko_newx_updates namespace used by Piko-derived builds is deliberately not
    // read: a feed URL saved there would otherwise redirect X Enhanced updates to Piko releases.
    static final String KEY_AUTO_CHECK = "auto_check_enabled";
    static final String KEY_CUSTOM_FEED_URL = "custom_feed_url";
    static final String KEY_LAST_CHECK_MS = "last_check_ms";
    static final String KEY_LAST_NOTIFIED_KEY = "last_notified_key";

    private AppUpdateConfig() {
    }

    /** Replaced via returnEarly(true) when NewX: App updates is applied. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Replaced via returnEarly(url) when defaultUpdateFeedUrl patch option is configured. */
    public static String getBakedFeedUrl() {
        return "";
    }

    public static String installedPatchVersion() {
        try {
            String version = Utils.getPatchesReleaseVersion();
            return UpdateManifest.stripVersionPrefix(version);
        } catch (Throwable ignored) {
            return "";
        }
    }

    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isAutoCheckEnabled(Context context) {
        return context == null || prefs(context).getBoolean(KEY_AUTO_CHECK, true);
    }

    public static void setAutoCheckEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_AUTO_CHECK, enabled).apply();
    }

    public static String getCustomFeedUrl(Context context) {
        if (context == null) return "";
        String stored = prefs(context).getString(KEY_CUSTOM_FEED_URL, "");
        String normalized = normalizeOptionalHttpsUrl(stored);
        return normalized == null ? "" : normalized;
    }

    /**
     * Persists a custom HTTPS update feed URL, or clears it when {@code url} is blank.
     *
     * @return {@code true} if valid and saved, {@code false} if rejected.
     */
    public static boolean setCustomFeedUrl(Context context, @Nullable String url) {
        if (context == null) return false;
        String normalized = normalizeOptionalHttpsUrl(url);
        if (normalized == null) return false;
        prefs(context).edit().putString(KEY_CUSTOM_FEED_URL, normalized).apply();
        return true;
    }

    @Nullable
    public static String normalizeOptionalHttpsUrl(@Nullable String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        String valid = UpdateManifest.sanitizeHttpsUrl(trimmed);
        return valid.isEmpty() ? null : valid;
    }

    public static String effectiveFeedUrl(Context context) {
        String custom = getCustomFeedUrl(context);
        if (!custom.isEmpty()) return custom;
        String baked = normalizeOptionalHttpsUrl(getBakedFeedUrl());
        return baked == null ? "" : baked;
    }

    public static boolean isDirectFeedConfigured(Context context) {
        return !effectiveFeedUrl(context).isEmpty();
    }

    public static long getLastCheckMs(Context context) {
        if (context == null) return 0L;
        return Math.max(0L, prefs(context).getLong(KEY_LAST_CHECK_MS, 0L));
    }

    public static void setLastCheckMs(Context context, long timestampMs) {
        if (context == null) return;
        prefs(context).edit().putLong(KEY_LAST_CHECK_MS, Math.max(0L, timestampMs)).apply();
    }

    public static boolean shouldRunAutoCheck(Context context, long nowMs) {
        if (context == null || !isPatchEnabled() || !isAutoCheckEnabled(context)) {
            return false;
        }
        long lastCheckMs = getLastCheckMs(context);
        if (lastCheckMs == 0L || nowMs < lastCheckMs) return true;
        return nowMs - lastCheckMs >= AUTO_CHECK_INTERVAL_MS;
    }

    public static String getLastNotifiedKey(Context context) {
        if (context == null) return "";
        String value = prefs(context).getString(KEY_LAST_NOTIFIED_KEY, "");
        return value == null ? "" : value;
    }

    public static void setLastNotifiedKey(Context context, @Nullable String key) {
        if (context == null) return;
        prefs(context).edit().putString(KEY_LAST_NOTIFIED_KEY, key == null ? "" : key).apply();
    }
}
