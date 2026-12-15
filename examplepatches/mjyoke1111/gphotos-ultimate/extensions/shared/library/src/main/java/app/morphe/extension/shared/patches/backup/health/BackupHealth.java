package app.morphe.extension.shared.patches.backup.health;

import android.content.Context;

import java.util.List;

import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/**
 * State for the Backup Health section.
 *
 * <p>Contract: with the master switch OFF (default) this class changes nothing about
 * Google Photos. It only stores two preferences and reads the existing log buffer.
 */
public final class BackupHealth {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_HEALTH_ENABLED = "morphe_backup_health_enabled";

    private BackupHealth() {
    }

    public static boolean isEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_KEY_HEALTH_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_KEY_HEALTH_ENABLED, enabled).apply();
    }

    public static List<BackupFailureParser.Failure> failures() {
        return BackupFailureParser.parse(LogBufferManager.snapshot());
    }

    public static int failureCount() {
        return failures().size();
    }

    public static String profileLabel() {
        try {
            return DeviceSpoofHelper.getProfileDisplayName();
        } catch (Throwable t) {
            return "Unknown";
        }
    }
}
