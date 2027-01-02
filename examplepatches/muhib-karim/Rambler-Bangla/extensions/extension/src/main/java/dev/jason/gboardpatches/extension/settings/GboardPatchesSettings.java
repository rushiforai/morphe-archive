package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;
import java.util.function.Function;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettings;

public final class GboardPatchesSettings {
    public static final String PREF_FILE = "gboard_patches_settings", PREF_KEY_SETTINGS_UI_LANGUAGE = "pref_settings_ui_language";
    public static final String PREF_KEY_DETAILED_MENU = "pref_detailed_menu_enabled";
    public static final boolean DEFAULT_DETAILED_MENU = false;
    public static final String PREF_KEY_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS = "pref_help_feedback_include_anonymous_logs";
    public static final boolean DEFAULT_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS = true;
    public static final String DEFAULT_SETTINGS_UI_LANGUAGE = GboardSettingsLocaleManager.LANGUAGE_SYSTEM;
    public interface Storage { SharedPreferences preferences(Context context); }
    private static volatile Storage storage = GboardPatchesSettings::appPreferences;
    private static volatile boolean userUnlockedLatch = false;
    private GboardPatchesSettings() { }

    public static void setStorage(Storage rep) { storage = rep != null ? rep : GboardPatchesSettings::appPreferences; }
    public static SharedPreferences preferences(Context ctx) {
        SharedPreferences p = storage.preferences(ctx);
        if (p == null) throw new IllegalStateException("Gboard patch settings are unavailable.");
        return p;
    }
    private static SharedPreferences appPreferences(Context ctx) {
        Context app = ctx == null ? null : ctx.getApplicationContext(), lookup = app != null ? app : ctx;
        if (lookup == null) throw new IllegalStateException("Context required for Gboard patch settings.");
        return lookup.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }
    public static Boolean readKeypressHapticsEnabled(Context c) {
        try { SharedPreferences p = preferencesOrNull(c); return p == null ? null : GboardKeypressHapticsSettings.readEnabled(p); }
        catch (Throwable ignored) { return null; }
    }
    public static boolean writeKeypressHapticsEnabled(Context c, boolean en) {
        try { SharedPreferences p = preferencesOrNull(c); return p != null && p.edit().putBoolean(GboardKeypressHapticsSettings.PREF_KEY_ENABLED, en).commit(); }
        catch (Throwable ignored) { return false; }
    }
    public static boolean readDetailedMenuEnabled(Context c) {
        try { SharedPreferences p = preferencesOrNull(c); return p == null ? DEFAULT_DETAILED_MENU : p.getBoolean(PREF_KEY_DETAILED_MENU, DEFAULT_DETAILED_MENU); }
        catch (Throwable ignored) { return DEFAULT_DETAILED_MENU; }
    }
    public static boolean writeDetailedMenuEnabled(Context c, boolean en) {
        try { SharedPreferences p = preferencesOrNull(c); return p != null && p.edit().putBoolean(PREF_KEY_DETAILED_MENU, en).commit(); }
        catch (Throwable ignored) { return false; }
    }
    public static boolean readHelpFeedbackIncludeAnonymousLogs(Context c) {
        try { SharedPreferences p = preferencesOrNull(c); return p == null ? DEFAULT_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS : p.getBoolean(PREF_KEY_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS, DEFAULT_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS); }
        catch (Throwable ignored) { return DEFAULT_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS; }
    }
    public static boolean writeHelpFeedbackIncludeAnonymousLogs(Context c, boolean en) {
        try { SharedPreferences p = preferencesOrNull(c); return p != null && p.edit().putBoolean(PREF_KEY_HELP_FEEDBACK_INCLUDE_ANONYMOUS_LOGS, en).commit(); }
        catch (Throwable ignored) { return false; }
    }
    public static void ensureDefaults(Context c) { if (c != null) ensureDefaults(preferencesOrNull(c)); }
    public static SharedPreferences preferencesOrNull(Context c) {
        if (!isUserUnlocked(c)) return null;
        try { return preferences(c); } catch (Throwable ignored) { return null; }
    }
    public static SharedPreferences credentialOnlyPreferencesOrNull(Context c, String prefFile) {
        if (c == null || prefFile == null || prefFile.isEmpty()) return null;
        Context app = c.getApplicationContext();
        Context base = app != null && !isDeviceProtectedStorage(app) ? app : (!isDeviceProtectedStorage(c) ? c : null);
        if (base == null || !isUserUnlocked(base)) return null;
        try { return base.getSharedPreferences(prefFile, Context.MODE_PRIVATE); } catch (Throwable ignored) { return null; }
    }
    private static boolean isDeviceProtectedStorage(Context c) { return c != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && c.isDeviceProtectedStorage(); }
    public static boolean isUserUnlocked(Context c) {
        if (c == null) return false;
        if (userUnlockedLatch || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        try {
            UserManager um = c.getSystemService(Context.USER_SERVICE) instanceof UserManager m ? m : c.getSystemService(UserManager.class);
            boolean unlocked = um == null || um.isUserUnlocked();
            if (unlocked && Build.FINGERPRINT != null && !"robolectric".equals(Build.FINGERPRINT)) userUnlockedLatch = true;
            return unlocked;
        } catch (Throwable ignored) { return false; }
    }
    public static <T> T readRuntimeSetting(Context c, Function<SharedPreferences, T> reader, T fallback) {
        try { SharedPreferences p = preferencesOrNull(c); if (p == null) return fallback; T v = reader.apply(p); return v != null ? v : fallback; }
        catch (RuntimeException ignored) { return fallback; }
    }
    public static void ensureDefaults(SharedPreferences p) {
        if (p != null && !p.contains(PREF_KEY_SETTINGS_UI_LANGUAGE)) p.edit().putString(PREF_KEY_SETTINGS_UI_LANGUAGE, DEFAULT_SETTINGS_UI_LANGUAGE).apply();
    }
}
