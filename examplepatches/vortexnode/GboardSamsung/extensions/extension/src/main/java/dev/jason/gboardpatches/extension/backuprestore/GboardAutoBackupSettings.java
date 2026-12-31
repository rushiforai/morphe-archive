package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Device-local Direct-Boot-safe preferences for scheduled auto-backups.
 *
 * <p>Stored separately from exported patch modules because SAF tree URI permissions are
 * device- and installation-scoped and cannot be transferred across devices.
 */
public final class GboardAutoBackupSettings {
    public static final String PREF_FILE = "gboard_patches_auto_backup";

    public static final String SCHEDULE_OFF = "off";
    public static final String SCHEDULE_DAILY = "daily";
    public static final String SCHEDULE_WEEKLY = "weekly";
    public static final String SCHEDULE_MONTHLY = "monthly";

    public static final long INTERVAL_DAILY_MS = 24L * 60L * 60L * 1000L;
    public static final long INTERVAL_WEEKLY_MS = 7L * INTERVAL_DAILY_MS;
    public static final long INTERVAL_MONTHLY_MS = 30L * INTERVAL_DAILY_MS;
    public static final long FAILURE_RETRY_BACKOFF_MS = 6L * 60L * 60L * 1000L;

    static final String PREF_KEY_SCHEDULE = "pref_auto_backup_schedule";
    static final String PREF_KEY_TREE_URI = "pref_auto_backup_tree_uri";
    static final String PREF_KEY_LAST_SUCCESS_AT = "pref_auto_backup_last_success_at";
    static final String PREF_KEY_LAST_ATTEMPT_AT = "pref_auto_backup_last_attempt_at";
    static final String PREF_KEY_LAST_ERROR = "pref_auto_backup_last_error";

    private GboardAutoBackupSettings() {
    }

    public static String normalizeSchedule(String value) {
        if (SCHEDULE_DAILY.equals(value)
                || SCHEDULE_WEEKLY.equals(value)
                || SCHEDULE_MONTHLY.equals(value)) {
            return value;
        }
        return SCHEDULE_OFF;
    }

    public static long intervalMsForSchedule(String schedule) {
        if (SCHEDULE_DAILY.equals(schedule)) {
            return INTERVAL_DAILY_MS;
        }
        if (SCHEDULE_WEEKLY.equals(schedule)) {
            return INTERVAL_WEEKLY_MS;
        }
        if (SCHEDULE_MONTHLY.equals(schedule)) {
            return INTERVAL_MONTHLY_MS;
        }
        return 0L;
    }

    public static String getSchedule(Context context) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return SCHEDULE_OFF;
        }
        return normalizeSchedule(prefs.getString(PREF_KEY_SCHEDULE, SCHEDULE_OFF));
    }

    public static void setSchedule(Context context, String schedule) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return;
        }
        prefs.edit().putString(PREF_KEY_SCHEDULE, normalizeSchedule(schedule)).apply();
    }

    public static String getTreeUri(Context context) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return "";
        }
        String value = prefs.getString(PREF_KEY_TREE_URI, "");
        return value == null ? "" : value.trim();
    }

    public static void setTreeUri(Context context, String treeUri) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return;
        }
        String sanitized = treeUri == null ? "" : treeUri.trim();
        prefs.edit()
                .putString(PREF_KEY_TREE_URI, sanitized)
                .remove(PREF_KEY_LAST_ERROR)
                .apply();
    }

    public static long getLastSuccessAt(Context context) {
        SharedPreferences prefs = openPrefs(context);
        return prefs == null ? 0L : prefs.getLong(PREF_KEY_LAST_SUCCESS_AT, 0L);
    }

    public static long getLastAttemptAt(Context context) {
        SharedPreferences prefs = openPrefs(context);
        return prefs == null ? 0L : prefs.getLong(PREF_KEY_LAST_ATTEMPT_AT, 0L);
    }

    public static String getLastError(Context context) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return "";
        }
        String value = prefs.getString(PREF_KEY_LAST_ERROR, "");
        return value == null ? "" : value;
    }

    public static void recordSuccess(Context context, long timestampMs) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .putLong(PREF_KEY_LAST_SUCCESS_AT, timestampMs)
                .putLong(PREF_KEY_LAST_ATTEMPT_AT, timestampMs)
                .remove(PREF_KEY_LAST_ERROR)
                .apply();
    }

    public static void recordFailure(Context context, long timestampMs, String error) {
        SharedPreferences prefs = openPrefs(context);
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .putLong(PREF_KEY_LAST_ATTEMPT_AT, timestampMs)
                .putString(PREF_KEY_LAST_ERROR, error == null ? "error" : error)
                .apply();
    }

    public static boolean isDue(
            String schedule,
            String treeUri,
            long lastSuccessAt,
            long lastAttemptAt,
            String lastError,
            long nowMs) {
        long intervalMs = intervalMsForSchedule(schedule);
        if (intervalMs <= 0L || treeUri == null || treeUri.trim().isEmpty()) {
            return false;
        }
        if (lastError != null && !lastError.isEmpty()
                && lastAttemptAt > 0L
                && nowMs - lastAttemptAt < FAILURE_RETRY_BACKOFF_MS) {
            return false;
        }
        if (lastSuccessAt <= 0L) {
            return true;
        }
        return nowMs - lastSuccessAt >= intervalMs;
    }

    /** Formats a SAF tree URI into a concise human-readable folder path. */
    public static String formatFolderDisplayName(String treeUri) {
        if (treeUri == null || treeUri.trim().isEmpty()) {
            return "";
        }
        try {
            String decoded = Uri.decode(treeUri);
            int treeMarker = decoded.lastIndexOf("/tree/");
            String tail = treeMarker >= 0 ? decoded.substring(treeMarker + 6) : decoded;
            int docMarker = tail.indexOf("/document/");
            if (docMarker >= 0) {
                tail = tail.substring(0, docMarker);
            }
            if (tail.startsWith("primary:")) {
                String rel = tail.substring("primary:".length());
                return rel.isEmpty() ? "/" : rel;
            }
            int colon = tail.indexOf(':');
            if (colon >= 0 && colon + 1 < tail.length()) {
                return tail.substring(colon + 1);
            }
            return tail;
        } catch (Throwable ignored) {
            return treeUri;
        }
    }

    private static SharedPreferences openPrefs(Context context) {
        return GboardPatchesSettings.openCeStore(context, PREF_FILE);
    }
}
