package dev.jason.gboardpatches.extension.ocr;

import android.content.*;

public final class GboardOcrSettings {
    public static final String PREF_FILE = "gboard_ocr_settings",
            PREF_KEY_ENGINE = "pref_ocr_engine", DEFAULT_ENGINE = "latin";
    private GboardOcrSettings() {}

    public static SharedPreferences preferences(Context ctx) {
        Context app = ctx == null ? null : ctx.getApplicationContext(), lookup = app != null ? app : ctx;
        return lookup == null ? null : lookup.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void ensureDefaults(Context ctx) { ensureDefaults(preferences(ctx)); }
    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return;
        String raw;
        try { raw = p.getString(PREF_KEY_ENGINE, DEFAULT_ENGINE); } catch (ClassCastException ignored) { raw = null; }
        String san = GboardOcrEngine.fromValue(raw).getSettingsValue();
        if (!p.contains(PREF_KEY_ENGINE) || !san.equals(raw)) p.edit().putString(PREF_KEY_ENGINE, san).apply();
    }

    public static GboardOcrEngine readEngine(Context ctx) { return readEngine(preferences(ctx)); }
    public static GboardOcrEngine readEngine(SharedPreferences p) { return GboardOcrEngine.fromValue(readEngineValue(p)); }
    public static String readEngineValue(SharedPreferences p) {
        if (p == null) return DEFAULT_ENGINE;
        try { return GboardOcrEngine.fromValue(p.getString(PREF_KEY_ENGINE, DEFAULT_ENGINE)).getSettingsValue(); }
        catch (ClassCastException ignored) { return DEFAULT_ENGINE; }
    }
    public static boolean writeEngine(Context ctx, String v) { return writeEngine(preferences(ctx), v); }
    public static boolean writeEngine(SharedPreferences p, String v) {
        try { return p != null && p.edit().putString(PREF_KEY_ENGINE, GboardOcrEngine.fromValue(v).getSettingsValue()).commit(); }
        catch (Throwable ignored) { return false; }
    }
}
