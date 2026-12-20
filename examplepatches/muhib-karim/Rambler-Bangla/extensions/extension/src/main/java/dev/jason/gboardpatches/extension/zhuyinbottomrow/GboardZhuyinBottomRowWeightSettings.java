package dev.jason.gboardpatches.extension.zhuyinbottomrow;

import android.content.*;

public final class GboardZhuyinBottomRowWeightSettings {
    public static final String PREF_FILE = "gboard_zhuyin_bottom_row_weight_settings",
            PREF_KEY_ENABLED = "pref_zhuyin_bottom_row_weights_enabled",
            PREF_KEY_WEIGHT_SWITCH_TO_SYMBOL = "pref_zhuyin_bottom_row_weight_switch_to_symbol",
            PREF_KEY_WEIGHT_A02 = "pref_zhuyin_bottom_row_weight_a02",
            PREF_KEY_WEIGHT_SWITCH_TO_NEXT_LANGUAGE = "pref_zhuyin_bottom_row_weight_switch_to_next_language",
            PREF_KEY_WEIGHT_SPACE = "pref_zhuyin_bottom_row_weight_space",
            PREF_KEY_WEIGHT_A06 = "pref_zhuyin_bottom_row_weight_a06",
            PREF_KEY_WEIGHT_A08 = "pref_zhuyin_bottom_row_weight_a08",
            PREF_KEY_WEIGHT_IME_ACTION = "pref_zhuyin_bottom_row_weight_ime_action";
    public static final boolean DEFAULT_ENABLED = false;
    public static final int MIN_WEIGHT = 1, MAX_WEIGHT = 500, DEFAULT_WEIGHT_SWITCH_TO_SYMBOL = 150,
            DEFAULT_WEIGHT_A02 = 100, DEFAULT_WEIGHT_SWITCH_TO_NEXT_LANGUAGE = 100, DEFAULT_WEIGHT_SPACE = 300,
            DEFAULT_WEIGHT_A06 = 100, DEFAULT_WEIGHT_A08 = 100, DEFAULT_WEIGHT_IME_ACTION = 150,
            RECOMMENDED_WEIGHT_SPACE = 200, RECOMMENDED_WEIGHT_A08 = 200;
    static final String[] WEIGHT_KEYS = {
            PREF_KEY_WEIGHT_SWITCH_TO_SYMBOL, PREF_KEY_WEIGHT_A02, PREF_KEY_WEIGHT_SWITCH_TO_NEXT_LANGUAGE,
            PREF_KEY_WEIGHT_SPACE, PREF_KEY_WEIGHT_A06, PREF_KEY_WEIGHT_A08, PREF_KEY_WEIGHT_IME_ACTION
    };
    static final int[] DEFAULT_WEIGHTS = {150, 100, 100, 300, 100, 100, 150};
    private static final int[] RECOMMENDED_WEIGHTS = {150, 100, 100, 200, 100, 200, 150};

    private GboardZhuyinBottomRowWeightSettings() {}

    public static SharedPreferences preferences(Context ctx) {
        Context app = ctx == null ? null : ctx.getApplicationContext(), t = app != null ? app : ctx;
        return t == null ? null : t.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }
    public static void ensureDefaults(Context c) { if (c != null) ensureDefaults(preferences(c)); }
    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor e = !p.contains(PREF_KEY_ENABLED) ? p.edit().putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED) : null;
        for (int i = 0; i < WEIGHT_KEYS.length; i++) {
            if (!p.contains(WEIGHT_KEYS[i])) (e != null ? e : (e = p.edit())).putInt(WEIGHT_KEYS[i], DEFAULT_WEIGHTS[i]);
        }
        if (e != null) e.apply();
    }

    public static boolean readEnabled(SharedPreferences p) {
        try { return p != null && p.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); } catch (ClassCastException ignored) { return DEFAULT_ENABLED; }
    }
    public static int readWeightSwitchToSymbol(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[0], DEFAULT_WEIGHTS[0]); }
    public static int readWeightA02(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[1], DEFAULT_WEIGHTS[1]); }
    public static int readWeightSwitchToNextLanguage(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[2], DEFAULT_WEIGHTS[2]); }
    public static int readWeightSpace(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[3], DEFAULT_WEIGHTS[3]); }
    public static int readWeightA06(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[4], DEFAULT_WEIGHTS[4]); }
    public static int readWeightA08(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[5], DEFAULT_WEIGHTS[5]); }
    public static int readWeightImeAction(SharedPreferences p) { return readWeight(p, WEIGHT_KEYS[6], DEFAULT_WEIGHTS[6]); }

    public static boolean writeEnabled(Context c, boolean on) { SharedPreferences p = preferences(c); ensureDefaults(p); return writeEnabled(p, on); }
    public static boolean writeEnabled(SharedPreferences p, boolean on) {
        try { return p != null && p.edit().putBoolean(PREF_KEY_ENABLED, on).commit(); } catch (Throwable ignored) { return false; }
    }
    public static boolean writeWeightSwitchToSymbol(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[0], w); }
    public static boolean writeWeightA02(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[1], w); }
    public static boolean writeWeightSwitchToNextLanguage(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[2], w); }
    public static boolean writeWeightSpace(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[3], w); }
    public static boolean writeWeightA06(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[4], w); }
    public static boolean writeWeightA08(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[5], w); }
    public static boolean writeWeightImeAction(Context c, int w) { return writeWeight(preferences(c), WEIGHT_KEYS[6], w); }
    public static boolean writeDefaultWeights(Context c) { return writePreset(c, DEFAULT_WEIGHTS); }
    public static boolean writeDefaultWeights(SharedPreferences p) { return writePreset(p, DEFAULT_WEIGHTS); }
    public static boolean writeRecommendedWeights(Context c) { return writePreset(c, RECOMMENDED_WEIGHTS); }
    public static boolean writeRecommendedWeights(SharedPreferences p) { return writePreset(p, RECOMMENDED_WEIGHTS); }

    private static boolean writePreset(Context c, int[] w) { SharedPreferences p = preferences(c); ensureDefaults(p); return writePreset(p, w); }
    private static boolean writePreset(SharedPreferences p, int[] w) {
        if (p == null) return false;
        try { SharedPreferences.Editor e = p.edit(); for (int i = 0; i < WEIGHT_KEYS.length; i++) e.putInt(WEIGHT_KEYS[i], w[i]); return e.commit(); }
        catch (Throwable ignored) { return false; }
    }
    public static int sanitizeWeight(int w) { return Math.max(MIN_WEIGHT, Math.min(w, MAX_WEIGHT)); }
    private static int readWeight(SharedPreferences p, String k, int def) {
        if (p == null) return def; try { return sanitizeWeight(p.getInt(k, def)); } catch (ClassCastException ignored) { return def; }
    }
    static boolean writeWeight(SharedPreferences p, String k, int w) {
        if (p == null) return false; ensureDefaults(p);
        try { return p.edit().putInt(k, sanitizeWeight(w)).commit(); } catch (Throwable ignored) { return false; }
    }

    public static final class SettingsSnapshot {
        public final boolean enabled;
        public final int switchToSymbolWeight, a02Weight, switchToNextLanguageWeight, spaceWeight, a06Weight, a08Weight, imeActionWeight;
        public SettingsSnapshot(boolean enabled, int s, int a02, int lang, int sp, int a06, int a08, int ime) {
            this.enabled = enabled; switchToSymbolWeight = sanitizeWeight(s); a02Weight = sanitizeWeight(a02);
            switchToNextLanguageWeight = sanitizeWeight(lang); spaceWeight = sanitizeWeight(sp);
            a06Weight = sanitizeWeight(a06); a08Weight = sanitizeWeight(a08); imeActionWeight = sanitizeWeight(ime);
        }
    }
}
