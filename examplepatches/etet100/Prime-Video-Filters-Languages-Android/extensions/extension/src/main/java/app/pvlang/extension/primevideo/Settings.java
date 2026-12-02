package app.pvlang.extension.primevideo;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/** Runtime options changed in the panel (SharedPreferences "pvlang_settings"). */
final class Settings {

    private static final String PREFS = "pvlang_settings";

    static final String ONLY_INCLUDED = "only_included";
    static final String ONLY_AUDIO = "only_audio";
    static final String ONLY_SUBTITLES = "only_subtitles";
    static final String DIM_INSTEAD_OF_HIDE = "dim_instead_of_hide";
    static final String TILE_BUTTONS = "tile_buttons";
    static final String LANGUAGE = "language";
    static final String FAB_Y = "fab_y";

    private static volatile SharedPreferences prefs;

    // Cached values – read on the UI thread during the draw phase.
    private static volatile boolean onlyIncluded;
    private static volatile boolean onlyAudio;
    private static volatile boolean onlySubtitles;
    private static volatile boolean dimInsteadOfHide = true;
    private static volatile boolean tileButtons = true;
    private static volatile String language = "";
    private static volatile boolean loaded;

    private Settings() {
    }

    private static SharedPreferences prefs() {
        if (prefs != null) return prefs;
        Context context = LanguageBadges.context();
        if (context != null) prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs;
    }

    private static void ensureLoaded() {
        if (loaded) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        onlyIncluded = p.getBoolean(ONLY_INCLUDED, false);
        onlyAudio = p.getBoolean(ONLY_AUDIO, false);
        onlySubtitles = p.getBoolean(ONLY_SUBTITLES, false);
        dimInsteadOfHide = p.getBoolean(DIM_INSTEAD_OF_HIDE, true);
        tileButtons = p.getBoolean(TILE_BUTTONS, true);
        language = p.getString(LANGUAGE, "");
        loaded = true;
    }

    static boolean onlyIncluded() {
        ensureLoaded();
        return onlyIncluded;
    }

    static boolean onlyAudio() {
        ensureLoaded();
        return onlyAudio;
    }

    static boolean onlySubtitles() {
        ensureLoaded();
        return onlySubtitles;
    }

    static boolean anyFilter() {
        ensureLoaded();
        return onlyIncluded || onlyAudio || onlySubtitles;
    }

    static boolean dimInsteadOfHide() {
        ensureLoaded();
        return dimInsteadOfHide;
    }

    static boolean tileButtons() {
        ensureLoaded();
        return tileButtons;
    }

    static boolean get(String key) {
        ensureLoaded();
        switch (key) {
            case ONLY_INCLUDED:
                return onlyIncluded;
            case ONLY_AUDIO:
                return onlyAudio;
            case ONLY_SUBTITLES:
                return onlySubtitles;
            case DIM_INSTEAD_OF_HIDE:
                return dimInsteadOfHide;
            case TILE_BUTTONS:
                return tileButtons;
            default:
                return false;
        }
    }

    static void set(String key, boolean value) {
        ensureLoaded();
        switch (key) {
            case ONLY_INCLUDED:
                onlyIncluded = value;
                break;
            case ONLY_AUDIO:
                onlyAudio = value;
                break;
            case ONLY_SUBTITLES:
                onlySubtitles = value;
                break;
            case DIM_INSTEAD_OF_HIDE:
                dimInsteadOfHide = value;
                break;
            case TILE_BUTTONS:
                tileButtons = value;
                break;
            default:
                return;
        }
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(key, value).apply();
        LanguageFetcher.refreshNow();
    }

    /** Language chosen in the panel; empty = device language. */
    static String languageOverride() {
        ensureLoaded();
        return language;
    }

    static void setLanguage(String code) {
        ensureLoaded();
        language = code == null ? "" : code.toLowerCase(Locale.ROOT);
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(LANGUAGE, language).apply();
    }

    static float fabY(float fallback) {
        SharedPreferences p = prefs();
        return p == null ? fallback : p.getFloat(FAB_Y, fallback);
    }

    static void setFabY(float y) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putFloat(FAB_Y, y).apply();
    }
}
