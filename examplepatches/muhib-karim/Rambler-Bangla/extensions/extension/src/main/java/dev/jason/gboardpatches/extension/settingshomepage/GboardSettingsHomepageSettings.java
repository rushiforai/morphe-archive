package dev.jason.gboardpatches.extension.settingshomepage;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;

public final class GboardSettingsHomepageSettings {
    private static final String TAG = "GboardPatches";
    public static final String PREF_FILE = "gboard_settings_homepage", PREF_KEY_MODE = "pref_settings_homepage_mode";
    public static final String PREF_KEY_FORCE_NEW_GUARD_PENDING = "pref_settings_homepage_force_new_guard_pending", PREF_KEY_FORCE_NEW_GUARD_PENDING_AT = "pref_settings_homepage_force_new_guard_pending_at";
    public static final String PREF_KEY_FORCE_NEW_GUARD_RECOVERED = "pref_settings_homepage_force_new_guard_recovered", PREF_KEY_FORCE_NEW_TRIAL_ARMED = "pref_settings_homepage_force_new_trial_armed";
    public static final String PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT = "pref_settings_homepage_force_new_trial_expires_at", PREF_KEY_FORCE_NEW_TRIAL_EXPIRED = "pref_settings_homepage_force_new_trial_expired";
    public static final String MODE_AUTO = "auto", MODE_FORCE_NEW = "force_new", MODE_FORCE_LEGACY = "force_legacy";
    public static final String LABEL_NEW = "New", LABEL_LEGACY = "Legacy";
    private static final long FORCE_NEW_SELECTION_WINDOW_MS = 10_000L, FORCE_NEW_GUARD_SUCCESS_DELAY_MS = 2500L;
    private static volatile long activeForceNewGuardAttemptAt, activeForceNewTrialExpiresAt;

    private GboardSettingsHomepageSettings() { }

    public static SharedPreferences preferences(Context context) {
        Context app = context.getApplicationContext();
        return (app != null ? app : context).getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void ensureDefaults(Context context) { if (context != null) ensureDefaults(preferences(context)); }
    public static void ensureDefaults(SharedPreferences preferences) { readModeAndEnsureDefaults(preferences); }
    public static String readMode(Context context) { return context == null ? MODE_AUTO : readModeAndEnsureDefaults(preferences(context)); }
    public static String readMode(SharedPreferences preferences) { return preferences == null ? MODE_AUTO : sanitizeMode(preferences.getString(PREF_KEY_MODE, MODE_AUTO)); }

    static String readModeAndEnsureDefaults(SharedPreferences preferences) {
        if (preferences == null) return MODE_AUTO;
        String stored = preferences.getString(PREF_KEY_MODE, MODE_AUTO), sanitized = sanitizeMode(stored);
        if (!preferences.contains(PREF_KEY_MODE) || !sanitized.equals(stored)) preferences.edit().putString(PREF_KEY_MODE, sanitized).apply();
        return sanitized;
    }

    public static void writeMode(Context context, String mode) {
        if (context == null) return;
        SharedPreferences prefs = preferences(context); writeMode(prefs, mode);
        if (MODE_FORCE_NEW.equals(sanitizeMode(mode))) {
            long expiresAt = readLongPreference(prefs, PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L);
            if (expiresAt > 0L) scheduleForceNewTrialExpiry(context, expiresAt);
        } else activeForceNewTrialExpiresAt = 0L;
    }

    private static void writeMode(SharedPreferences preferences, String mode) {
        if (preferences == null) return;
        String sanitized = sanitizeMode(mode);
        SharedPreferences.Editor editor = preferences.edit().putString(PREF_KEY_MODE, sanitized);
        clearForceNewGuard(editor);
        boolean armed = MODE_FORCE_NEW.equals(sanitized);
        long expiresAt = armed ? System.currentTimeMillis() + FORCE_NEW_SELECTION_WINDOW_MS : 0L;
        putTrialState(editor, armed, expiresAt, false);
        activeForceNewTrialExpiresAt = expiresAt;
        editor.apply(); activeForceNewGuardAttemptAt = 0L;
    }

    public static boolean isAutoMode(Context context) { return MODE_AUTO.equals(readMode(context)); }
    public static String currentHomepageLabel(Context context) { return isCurrentHomepageNew(context) ? LABEL_NEW : LABEL_LEGACY; }

    public static boolean isCurrentHomepageNew(Context context) {
        String mode = readMode(context);
        if (MODE_FORCE_NEW.equals(mode)) {
            SharedPreferences prefs = preferences(context); ensureDefaults(prefs);
            return !isForceNewCrashRecoveryActive(prefs) && !isForceNewTrialExpired(prefs) && !isForceNewTrialWindowExpired(prefs);
        }
        if (MODE_FORCE_LEGACY.equals(mode)) return false;
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && (readExpressiveSystemProperty(context) || readExpressiveAconfigFlag(context));
    }

    public static boolean isForceNewSupported(Context context) {
        return context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && (hasExpressiveAconfigRuntime(context) || readExpressiveSystemProperty(context));
    }

    public static boolean isForceNewCrashRecoveryActive(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_FORCE_NEW_GUARD_RECOVERED, false); }

    public static void recoverForceNewFailure(Context context, String reason, Throwable throwable) {
        if (context == null) return;
        try {
            SharedPreferences prefs = preferences(context); ensureDefaults(prefs);
            if (MODE_FORCE_NEW.equals(readMode(prefs)) || isForceNewTrialArmed(prefs)
                    || readBooleanPreference(prefs, PREF_KEY_FORCE_NEW_GUARD_PENDING, false)) markForceNewCrashRecovery(prefs);
            logWarning(reason, throwable);
        } catch (Throwable failure) { logWarning("Failed to persist settings homepage recovery state", failure); }
    }

    static void recoverForceNewPolicyFailure(Context context, SharedPreferences preferences, String reason, Throwable throwable) {
        try {
            SharedPreferences recoveryPrefs = preferences == null && context != null ? preferences(context) : preferences;
            markForceNewCrashRecovery(recoveryPrefs); logWarning(reason, throwable);
        } catch (Throwable failure) { logWarning("Failed to persist settings homepage recovery state", failure); }
    }

    public static boolean isForceNewTrialArmed(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_FORCE_NEW_TRIAL_ARMED, false); }
    public static boolean isForceNewTrialExpired(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_FORCE_NEW_TRIAL_EXPIRED, false); }

    public static boolean isForceNewTrialWindowExpired(SharedPreferences preferences) {
        if (!isForceNewTrialArmed(preferences)) return false;
        long expiresAt = readLongPreference(preferences, PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L);
        return expiresAt > 0L && System.currentTimeMillis() > expiresAt;
    }

    public static boolean expireForceNewTrialIfNeeded(SharedPreferences preferences) {
        if (!isForceNewTrialWindowExpired(preferences)) return false;
        markForceNewTrialExpired(preferences); return true;
    }

    public static long readForceNewTrialRemainingMs(SharedPreferences preferences) {
        if (!isForceNewTrialArmed(preferences)) return 0L;
        long expiresAt = readLongPreference(preferences, PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L);
        return expiresAt <= 0L ? 0L : Math.max(0L, expiresAt - System.currentTimeMillis());
    }

    public static long readForceNewTrialRemainingSeconds(SharedPreferences preferences) {
        long ms = readForceNewTrialRemainingMs(preferences); return ms <= 0L ? 0L : (ms + 999L) / 1000L;
    }

    private static String sanitizeMode(String v) { return MODE_FORCE_NEW.equals(v) ? MODE_FORCE_NEW : (MODE_FORCE_LEGACY.equals(v) ? MODE_FORCE_LEGACY : MODE_AUTO); }

    private static boolean readExpressiveSystemProperty(Context context) {
        try {
            Object v = Class.forName("android.os.SystemProperties", false, context.getClassLoader())
                    .getMethod("getBoolean", String.class, Boolean.TYPE).invoke(null, "is_expressive_design_enabled", false);
            return v instanceof Boolean b && b;
        } catch (Throwable ignored) { return false; }
    }

    static boolean resolveForceNewSettingsStyle(Context context, SharedPreferences preferences) {
        if (isForceNewCrashRecoveryActive(preferences) || isForceNewTrialExpired(preferences)) return false;
        if (isForceNewTrialWindowExpired(preferences)) {
            markForceNewTrialExpired(preferences); Log.w(TAG, "Recovered settings homepage to legacy after force-new trial timed out"); return false;
        }
        if (isForceNewTrialArmed(preferences) && readLongPreference(preferences, PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L) <= 0L) {
            markForceNewTrialExpired(preferences); Log.w(TAG, "Recovered settings homepage to legacy after force-new trial lost its deadline"); return false;
        }
        long pendingAt = readLongPreference(preferences, PREF_KEY_FORCE_NEW_GUARD_PENDING_AT, 0L);
        if (readBooleanPreference(preferences, PREF_KEY_FORCE_NEW_GUARD_PENDING, false)) {
            if (pendingAt != 0L && pendingAt == activeForceNewGuardAttemptAt) return true;
            markForceNewCrashRecovery(preferences); Log.w(TAG, "Recovered settings homepage to legacy after a previous force-new crash"); return false;
        }
        long attemptAt = System.currentTimeMillis();
        preferences.edit().putBoolean(PREF_KEY_FORCE_NEW_GUARD_PENDING, true).putLong(PREF_KEY_FORCE_NEW_GUARD_PENDING_AT, attemptAt)
                .putBoolean(PREF_KEY_FORCE_NEW_GUARD_RECOVERED, false).apply();
        activeForceNewGuardAttemptAt = attemptAt; scheduleForceNewGuardClear(context, attemptAt); return true;
    }

    private static void postMainDelayed(Context context, long delayMs, String errLog, java.util.function.Consumer<Context> task) {
        Context app = context != null ? context.getApplicationContext() : null, lookup = app != null ? app : context;
        if (lookup == null) return;
        try { new Handler(Looper.getMainLooper()).postDelayed(() -> task.accept(lookup), delayMs); }
        catch (Throwable t) { Log.w(TAG, errLog, t); }
    }

    private static void scheduleForceNewGuardClear(Context context, long attemptAt) {
        postMainDelayed(context, FORCE_NEW_GUARD_SUCCESS_DELAY_MS, "Failed to schedule force-new settings guard clear", lookup -> {
            SharedPreferences cur = preferences(lookup);
            if (readLongPreference(cur, PREF_KEY_FORCE_NEW_GUARD_PENDING_AT, 0L) != attemptAt) return;
            cur.edit().putBoolean(PREF_KEY_FORCE_NEW_GUARD_PENDING, false).putLong(PREF_KEY_FORCE_NEW_GUARD_PENDING_AT, 0L)
                    .putBoolean(PREF_KEY_FORCE_NEW_TRIAL_ARMED, false).putLong(PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L).apply();
            if (activeForceNewGuardAttemptAt == attemptAt) activeForceNewGuardAttemptAt = 0L;
        });
    }

    private static void scheduleForceNewTrialExpiry(Context context, long expiresAt) {
        if (expiresAt <= 0L) return;
        activeForceNewTrialExpiresAt = expiresAt;
        long delayMs = Math.max(0L, expiresAt - System.currentTimeMillis()) + 50L;
        postMainDelayed(context, delayMs, "Failed to schedule force-new trial timeout", lookup -> {
            try {
                SharedPreferences cur = preferences(lookup);
                if (readLongPreference(cur, PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L) != expiresAt
                        || activeForceNewTrialExpiresAt != expiresAt || !isForceNewTrialArmed(cur)) return;
                markForceNewTrialExpired(cur); Log.w(TAG, "Recovered settings homepage to legacy after scheduled force-new trial timeout");
            } catch (Throwable t) { Log.w(TAG, "Failed to persist scheduled force-new trial timeout", t); }
        });
    }

    private static void clearForceNewGuard(SharedPreferences.Editor e) {
        e.putBoolean(PREF_KEY_FORCE_NEW_GUARD_PENDING, false).putLong(PREF_KEY_FORCE_NEW_GUARD_PENDING_AT, 0L).putBoolean(PREF_KEY_FORCE_NEW_GUARD_RECOVERED, false);
    }
    private static void putTrialState(SharedPreferences.Editor e, boolean armed, long expiresAt, boolean expired) {
        e.putBoolean(PREF_KEY_FORCE_NEW_TRIAL_ARMED, armed).putLong(PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, expiresAt).putBoolean(PREF_KEY_FORCE_NEW_TRIAL_EXPIRED, expired);
    }
    private static void markForceNewCrashRecovery(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor e = p.edit(); clearForceNewGuard(e); e.putBoolean(PREF_KEY_FORCE_NEW_GUARD_RECOVERED, true).apply();
        activeForceNewGuardAttemptAt = 0L;
    }
    private static void markForceNewTrialExpired(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor e = p.edit(); clearForceNewGuard(e); putTrialState(e, false, 0L, true); e.apply();
        activeForceNewGuardAttemptAt = 0L; activeForceNewTrialExpiresAt = 0L;
    }

    private static boolean hasExpressiveAconfigRuntime(Context c) { try { return loadAconfigPackage(c) != null; } catch (Throwable ignored) { return false; } }
    private static boolean readExpressiveAconfigFlag(Context c) {
        try { Object pkg = loadAconfigPackage(c); return pkg.getClass().getMethod("getBooleanFlagValue", String.class, Boolean.TYPE).invoke(pkg, "is_expressive_design_enabled", false) instanceof Boolean b && b; }
        catch (Throwable ignored) { return false; }
    }
    private static Object loadAconfigPackage(Context c) throws Exception {
        return Class.forName("android.os.flagging.AconfigPackage", false, c != null ? c.getClassLoader() : null)
                .getMethod("load", String.class).invoke(null, "com.android.settingslib.widget.theme.flags");
    }
    private static boolean readBooleanPreference(SharedPreferences p, String k, boolean def) {
        if (p == null) return def; Object v = p.getAll().get(k);
        return v instanceof Boolean b ? b : (v instanceof String s ? Boolean.parseBoolean(s) : def);
    }
    private static long readLongPreference(SharedPreferences p, String k, long def) {
        if (p == null) return def; Object v = p.getAll().get(k);
        if (v instanceof Number n) return n.longValue();
        if (v instanceof String s) try { return Long.parseLong(s); } catch (NumberFormatException ignored) {}
        return def;
    }
    private static void logWarning(String msg, Throwable t) { try { if (t != null) Log.w(TAG, msg, t); else Log.w(TAG, msg); } catch (Throwable ignored) {} }
}
