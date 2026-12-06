package app.southstar21.extension.instagram.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.southstar21.extension.instagram.ads.HideAdsPatch;
import app.southstar21.extension.instagram.consciousgate.ConsciousGatePatch;
import app.southstar21.extension.instagram.mascot.MascotPatch;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.navbuttons.HideNavigationButtonsPatch;
import app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch;
import app.southstar21.extension.instagram.reels.DisableReelsPatch;

/** Registry and storage of every patch's settings. */
public final class Settings {
    private static final String PREFERENCES = "southstar21_patches";
    private static SharedPreferences preferences;
    private static Context appContext;

    private Settings() {
    }

    /**
     * Every patch with settings, in menu order. Add new patches here.
     * A method rather than a field so patch classes load only when the menu needs them.
     */
    private static List<PatchSettings> all() {
        return Arrays.asList(
                LiquidGlassNavBarPatch.SETTINGS,
                LiquidGlassNavBarPatch.EFFECTS,
                HideNavigationButtonsPatch.SETTINGS,
                DisableReelsPatch.SETTINGS,
                HideAdsPatch.SETTINGS,
                ConsciousGatePatch.SETTINGS,
                MascotPatch.SETTINGS,
                ViewProfilePicturePatch.SETTINGS
        );
    }

    /** Patches that were selected in Morphe Manager when patching. */
    public static List<PatchSettings> includedPatches() {
        List<PatchSettings> included = new ArrayList<>();
        for (PatchSettings patch : all()) {
            if (patch.isIncluded()) included.add(patch);
        }
        return included;
    }

    public static void init(Context context) {
        if (preferences == null) {
            appContext = context.getApplicationContext();
            preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        }
    }

    static SharedPreferences preferences() {
        if (preferences == null) throw new IllegalStateException("Settings.init() not called");
        return preferences;
    }

    /**
     * Some hooks run before the main activity has focus (e.g. while Instagram builds its tab
     * list), so this loads the preferences from the application if init() hasn't run yet.
     */
    /** The application, for formatting that follows the phone's settings, or null. */
    static Context contextOrNull() {
        preferencesOrNull();
        return appContext;
    }

    /**
     * Calls {@code listener} whenever a stored setting changes. The preferences hold
     * listeners weakly, so keep a reference. Returns false if the preferences aren't
     * available yet.
     */
    public static boolean addChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return false;
        prefs.registerOnSharedPreferenceChangeListener(listener);
        return true;
    }

    /**
     * A stored flag that isn't a setting (reset leaves it alone), or {@code compute}'s answer,
     * stored the first time so it never changes after. Null while the preferences aren't there.
     */
    public static Boolean decideOnce(String key, java.util.concurrent.Callable<Boolean> compute) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return null;
        if (prefs.contains(key)) return prefs.getBoolean(key, false);
        boolean value;
        try {
            value = compute.call();
        } catch (Exception e) {
            return null;
        }
        prefs.edit().putBoolean(key, value).apply();
        return value;
    }

    /** A stored set of strings that isn't a setting (reset leaves it alone). Empty if there are no preferences yet. */
    public static java.util.Set<String> storedSet(String key) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return new java.util.HashSet<>();
        java.util.Set<String> stored = prefs.getStringSet(key, null);
        return stored == null ? new java.util.HashSet<>() : new java.util.HashSet<>(stored);
    }

    public static void storeSet(String key, java.util.Set<String> values) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs != null) prefs.edit().putStringSet(key, new java.util.HashSet<>(values)).apply();
    }

    /** The application, or null this early. */
    public static Context applicationOrNull() {
        return contextOrNull();
    }

    public static SharedPreferences preferencesOrNull() {
        if (preferences == null) {
            try {
                Context app = (Context) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (app != null) init(app);
            } catch (Throwable ignored) {
                // Falls back to the defaults.
            }
        }
        return preferences;
    }
}
