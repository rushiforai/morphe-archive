package app.southstar21.extension.instagram.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.southstar21.extension.shared.settings.Tr;

/**
 * The settings menu's language: the phone's (the default), Instagram's, or one picked in the menu.
 * Only the menu and the patches' own sheets and notes change; Instagram keeps its own language.
 * Not a {@link Setting}, so Reset all settings leaves it alone.
 */
public final class MenuLanguage {
    static final String KEY = "menu_language";

    private MenuLanguage() {
    }

    /** {@link Tr#SYSTEM}, {@link Tr#APP} or a language's code. */
    public static String choice() {
        SharedPreferences prefs = Settings.preferencesOrNull();
        String value = prefs != null ? prefs.getString(KEY, Tr.SYSTEM) : Tr.SYSTEM;
        return value == null || value.isEmpty() ? Tr.SYSTEM : value;
    }

    public static void set(String choice) {
        SharedPreferences prefs = Settings.preferencesOrNull();
        if (prefs != null) prefs.edit().putString(KEY, choice).apply();
    }

    /**
     * Uses the chosen language for the menu's text. Called as the menu opens, with its activity, so a
     * change to the phone's or Instagram's language shows the next time.
     */
    public static void apply(Context context) {
        try {
            Tr.use(context, choice());
        } catch (Throwable ignored) {
            // English, as before.
        }
    }
}
