package dev.jason.gboardpatches.extension.hidelongpressaccents;

import android.content.SharedPreferences;
import java.util.Map;

public final class GboardHideLongPressAccentsSettings {
    public static final String ENABLED = "pref_hide_long_press_accents_enabled", KEPT_CHARS = "pref_hide_long_press_accents_kept_chars";

    public static final class Snapshot {
        public static final Snapshot DISABLED = new Snapshot(false, "");
        public final boolean enabled; public final String keptChars;
        public Snapshot(boolean enabled, String keptChars) { this.enabled = enabled; this.keptChars = keptChars == null ? "" : keptChars; }
    }

    private GboardHideLongPressAccentsSettings() {}
    public static boolean enabled(SharedPreferences p) { return snapshot(p).enabled; }
    public static String keptChars(SharedPreferences p) { return snapshot(p).keptChars; }

    public static Snapshot snapshot(SharedPreferences p) {
        if (p == null) return Snapshot.DISABLED;
        try {
            Map<String, ?> all = p.getAll(); if (all == null) return Snapshot.DISABLED;
            Object rawEn = all.get(ENABLED), rawKept = all.get(KEPT_CHARS);
            boolean en = Boolean.TRUE.equals(rawEn) || (rawEn instanceof String s && "true".equalsIgnoreCase(s));
            String kept = rawKept instanceof String s ? GboardHideLongPressAccentsPolicy.normalizeKeptChars(s) : "";
            return new Snapshot(en, kept);
        } catch (Throwable ignored) { return Snapshot.DISABLED; }
    }
}
