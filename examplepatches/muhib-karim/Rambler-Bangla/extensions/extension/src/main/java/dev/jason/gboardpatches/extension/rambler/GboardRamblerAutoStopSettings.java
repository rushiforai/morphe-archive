package dev.jason.gboardpatches.extension.rambler;

import android.content.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Stored silence length (seconds) for stopping Rambler voice typing automatically. */
public final class GboardRamblerAutoStopSettings {
    public static final String PREF_KEY_SECONDS = "pref_rambler_auto_stop_seconds";
    public static final int OFF = 0, DEFAULT_SECONDS = OFF, MIN_SECONDS = 1, MAX_SECONDS = 59;
    private static final int[] PRESETS = {OFF, 3, 5};
    private GboardRamblerAutoStopSettings() {}

    public static int[] presets() { return PRESETS.clone(); }
    public static boolean isPreset(int s) { for (int p : PRESETS) if (p == s) return true; return false; }
    public static boolean isValidSeconds(int s) { return s == OFF || (s >= MIN_SECONDS && s <= MAX_SECONDS); }

    public static int readSeconds(SharedPreferences p) {
        if (p == null) return DEFAULT_SECONDS;
        try {
            Object raw = p.getAll().get(PREF_KEY_SECONDS);
            int s;
            if (raw instanceof Number n) { long v = n.longValue(); if (v != n.doubleValue() || v < OFF || v > MAX_SECONDS) return DEFAULT_SECONDS; s = (int) v; }
            else if (raw instanceof String text) s = Integer.parseInt(text.trim());
            else return DEFAULT_SECONDS;
            return isValidSeconds(s) ? s : DEFAULT_SECONDS;
        } catch (Throwable ignored) { return DEFAULT_SECONDS; }
    }

    public static int readRuntimeSeconds(Context ctx) {
        try { Integer s = GboardPatchesSettings.readRuntimeSetting(ctx, GboardRamblerAutoStopSettings::readSeconds, DEFAULT_SECONDS); return s == null ? DEFAULT_SECONDS : s; }
        catch (Throwable ignored) { return DEFAULT_SECONDS; }
    }

    public static boolean writeSeconds(SharedPreferences p, int s) {
        try { return p != null && isValidSeconds(s) && p.edit().putInt(PREF_KEY_SECONDS, s).commit(); } catch (Throwable ignored) { return false; }
    }
}
